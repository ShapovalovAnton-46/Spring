package com.example.apartmentrental.controller;

import com.example.apartmentrental.model.Apartment;
import com.example.apartmentrental.model.ApartmentSearchParameters;
import com.example.apartmentrental.model.PageResponse;
import com.example.apartmentrental.service.ApartmentService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.flipkart.zjsonpatch.JsonPatch;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;

@RestController
@RequestMapping("/api/v1/apartments")
@Tag(name = "Apartments", description = "REST API для керування оголошеннями про оренду квартир")
public class ApartmentRestController {

    private static final String JSON_PATCH = "application/json-patch+json";
    private static final String MERGE_PATCH = "application/merge-patch+json";

    private final ApartmentService apartmentService;
    private final ObjectMapper objectMapper;

    public ApartmentRestController(ApartmentService apartmentService, ObjectMapper objectMapper) {
        this.apartmentService = apartmentService;
        this.objectMapper = objectMapper;
    }

    @GetMapping
    @Operation(summary = "Отримати список квартир", description = "Повертає список оголошень із підтримкою фільтрації, сортування та пагінації. Нумерація сторінок починається з 0; розмір сторінки — від 1 до 100.")
    public PageResponse<Apartment> getApartments(
            @Parameter(description = "Пошук підрядка у назві або адресі") @RequestParam(required = false) String location,
            @Parameter(description = "Точна кількість кімнат") @RequestParam(required = false) Integer rooms,
            @Parameter(description = "Мінімальна ціна за місяць") @RequestParam(required = false) BigDecimal minPrice,
            @Parameter(description = "Максимальна ціна за місяць") @RequestParam(required = false) BigDecimal maxPrice,
            @Parameter(description = "Мінімальна площа у м²") @RequestParam(required = false) Double minArea,
            @Parameter(description = "Максимальна площа у м²") @RequestParam(required = false) Double maxArea,
            @Parameter(description = "Наявність меблів") @RequestParam(required = false) Boolean furnished,
            @Parameter(description = "Номер сторінки, починаючи з 0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Кількість елементів на сторінці (1–100)") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Поле сортування: id, title, address, price, rooms, area або floor") @RequestParam(defaultValue = "id") String sortBy,
            @Parameter(description = "Напрям сортування: asc або desc") @RequestParam(defaultValue = "asc") String sortDirection) {

        ApartmentSearchParameters filters = new ApartmentSearchParameters();
        filters.setLocation(location);
        filters.setRooms(rooms);
        filters.setMinPrice(minPrice);
        filters.setMaxPrice(maxPrice);
        filters.setMinArea(minArea);
        filters.setMaxArea(maxArea);
        filters.setFurnished(furnished);
        return apartmentService.searchPaged(filters, page, size, sortBy, sortDirection);
    }

    @PostMapping
    @Operation(summary = "Створити квартиру", description = "Створює нове оголошення. Ідентифікатор генерується сервером. У разі успіху повертає 201 Created та заголовок Location.")
    public ResponseEntity<Apartment> createApartment(@RequestBody Apartment apartment) {
        Apartment created = apartmentService.create(apartment);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(created.getId()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Отримати квартиру за ID", description = "Повертає повне представлення квартири за унікальним ідентифікатором.")
    public Apartment getApartment(@PathVariable Long id) {
        return apartmentService.findRequired(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Повністю оновити квартиру", description = "Замінює всі редаговані поля квартири переданими значеннями. Поля, які не передані, не вважаються частковим оновленням; для цього використовуйте PATCH.")
    public Apartment replaceApartment(@PathVariable Long id, @RequestBody Apartment apartment) {
        return apartmentService.replace(id, apartment);
    }

    @PatchMapping(value = "/{id}", consumes = JSON_PATCH)
    @Operation(summary = "Частково оновити квартиру (JSON Patch, RFC 6902)", description = "Застосовує масив операцій JSON Patch (add, remove, replace, move, copy, test) до JSON-представлення квартири. Властивість id є незмінною.")
    public Apartment applyJsonPatch(@PathVariable Long id, @RequestBody JsonNode patchDocument) {
        if (!patchDocument.isArray()) {
            throw new IllegalArgumentException("JSON Patch повинен бути масивом операцій.");
        }
        rejectIdModification(patchDocument);
        Apartment current = apartmentService.findRequired(id);
        try {
            JsonNode source = objectMapper.valueToTree(current);
            JsonNode patched = JsonPatch.apply(patchDocument, source);
            Apartment result = objectMapper.treeToValue(patched, Apartment.class);
            return apartmentService.savePatched(id, result);
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalArgumentException("Не вдалося застосувати JSON Patch: " + safeMessage(ex));
        }
    }

    @PatchMapping(value = "/{id}", consumes = MERGE_PATCH)
    @Operation(summary = "Частково оновити квартиру (JSON Merge Patch, RFC 7386)", description = "Застосовує JSON Merge Patch: надіслані властивості замінюються, вкладені об'єкти об'єднуються, а властивості зі значенням null видаляються з документа. Властивість id є незмінною.")
    public Apartment applyMergePatch(@PathVariable Long id, @RequestBody JsonNode mergePatch) {
        if (!mergePatch.isObject()) {
            throw new IllegalArgumentException("JSON Merge Patch для квартири повинен бути JSON-об'єктом.");
        }
        if (mergePatch.has("id")) {
            throw new IllegalArgumentException("Поле id є незмінним і не може оновлюватися.");
        }
        Apartment current = apartmentService.findRequired(id);
        try {
            ObjectNode target = (ObjectNode) objectMapper.valueToTree(current);
            JsonNode merged = merge(target, mergePatch);
            Apartment result = objectMapper.treeToValue(merged, Apartment.class);
            return apartmentService.savePatched(id, result);
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalArgumentException("Не вдалося застосувати JSON Merge Patch: " + safeMessage(ex));
        }
    }

    @DeleteMapping("/{id}")
    @org.springframework.web.bind.annotation.ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Видалити квартиру", description = "Видаляє оголошення за ідентифікатором. У разі успіху тіло відповіді відсутнє (204 No Content).")
    public void deleteApartment(@PathVariable Long id) {
        apartmentService.deleteRequired(id);
    }

    /** RFC 7386 recursive merge. A null value removes the corresponding member. */
    private JsonNode merge(JsonNode target, JsonNode patch) {
        if (!patch.isObject()) {
            return patch.deepCopy();
        }
        ObjectNode result = target != null && target.isObject()
                ? ((ObjectNode) target).deepCopy() : objectMapper.createObjectNode();
        patch.fields().forEachRemaining(entry -> {
            String field = entry.getKey();
            JsonNode value = entry.getValue();
            if (value.isNull()) {
                result.remove(field);
            } else if (value.isObject()) {
                result.set(field, merge(result.get(field), value));
            } else {
                result.set(field, value.deepCopy());
            }
        });
        return result;
    }

    private void rejectIdModification(JsonNode patchDocument) {
        for (JsonNode operation : patchDocument) {
            if (!operation.isObject() || !operation.hasNonNull("op") || !operation.hasNonNull("path")) {
                throw new IllegalArgumentException("Кожна операція JSON Patch повинна містити op і path.");
            }
            String path = operation.get("path").asText();
            if (path.equals("/id") || path.startsWith("/id/")) {
                throw new IllegalArgumentException("Поле id є незмінним і не може оновлюватися.");
            }
            if (operation.hasNonNull("from")) {
                String from = operation.get("from").asText();
                if (from.equals("/id") || from.startsWith("/id/")) {
                    throw new IllegalArgumentException("Поле id є незмінним і не може використовуватися в операції PATCH.");
                }
            }
        }
    }

    private String safeMessage(Exception ex) {
        return ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage();
    }
}
