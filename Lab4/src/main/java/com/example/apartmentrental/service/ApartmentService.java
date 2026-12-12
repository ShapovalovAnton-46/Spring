package com.example.apartmentrental.service;

import com.example.apartmentrental.config.RentalSettings;
import com.example.apartmentrental.model.Apartment;
import com.example.apartmentrental.model.ApartmentSearchParameters;
import com.example.apartmentrental.model.PageResponse;
import com.example.apartmentrental.repository.ApartmentRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class ApartmentService {

    private static final int MAX_PAGE_SIZE = 100;
    private static final List<String> SORT_FIELDS = List.of(
            "id", "title", "address", "price", "rooms", "area", "floor");

    private final ApartmentRepository apartmentRepository;
    private final ObjectProvider<ApartmentSearchParameters> searchParametersProvider;

    // Field injection is kept from laboratory work 3 as a Spring DI demonstration.
    @Autowired
    private ApartmentValidator apartmentValidator;

    private RentalSettings rentalSettings;

    public ApartmentService(ApartmentRepository apartmentRepository,
                            ObjectProvider<ApartmentSearchParameters> searchParametersProvider) {
        this.apartmentRepository = apartmentRepository;
        this.searchParametersProvider = searchParametersProvider;
    }

    // Setter injection is kept from laboratory work 3.
    @Autowired
    public void setRentalSettings(RentalSettings rentalSettings) {
        this.rentalSettings = rentalSettings;
    }

    public List<Apartment> findAll() {
        return apartmentRepository.findAll();
    }

    public Optional<Apartment> findById(Long id) {
        return apartmentRepository.findById(id);
    }

    public Apartment findRequired(Long id) {
        return apartmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Квартиру з id=" + id + " не знайдено."));
    }

    public Apartment save(Apartment apartment) {
        apartmentValidator.validate(apartment);
        if (apartment.getId() != null && apartmentRepository.findById(apartment.getId()).isEmpty()) {
            throw new EntityNotFoundException("Квартиру з id=" + apartment.getId() + " не знайдено.");
        }
        return apartmentRepository.save(apartment);
    }

    public Apartment create(Apartment apartment) {
        if (apartment == null) {
            throw new IllegalArgumentException("Тіло запиту повинно містити JSON-об'єкт квартири.");
        }
        apartment.setId(null);
        return save(apartment);
    }

    /** PUT semantics: all writable fields are replaced by the submitted representation. */
    public Apartment replace(Long id, Apartment replacement) {
        findRequired(id);
        if (replacement == null) {
            throw new IllegalArgumentException("Тіло запиту повинно містити JSON-об'єкт квартири.");
        }
        replacement.setId(id);
        return save(replacement);
    }

    /** Saves an already merged JSON Patch / JSON Merge Patch representation. */
    public Apartment savePatched(Long id, Apartment patched) {
        findRequired(id);
        if (patched == null) {
            throw new IllegalArgumentException("Результат PATCH повинен бути JSON-об'єктом квартири.");
        }
        patched.setId(id);
        return save(patched);
    }

    public void deleteRequired(Long id) {
        findRequired(id);
        apartmentRepository.deleteById(id);
    }

    public void delete(Long id) {
        apartmentRepository.deleteById(id);
    }

    public String getCurrencyLabel() {
        return rentalSettings.getCurrencyLabel();
    }

    /** Existing unpaged search method used by the Thymeleaf pages from laboratory work 3. */
    public List<Apartment> search(ApartmentSearchParameters formParameters) {
        return filter(formParameters);
    }

    /** Filter, sort and paginate the same Apartment resource for the REST API. */
    public PageResponse<Apartment> searchPaged(ApartmentSearchParameters formParameters,
                                                int page, int size,
                                                String sortBy, String sortDirection) {
        if (page < 0) {
            throw new IllegalArgumentException("Параметр page не може бути від'ємним.");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("Параметр size повинен бути в діапазоні від 1 до 100.");
        }
        if (sortBy == null || !SORT_FIELDS.contains(sortBy)) {
            throw new IllegalArgumentException("Непідтримуване поле сортування. Дозволено: " + SORT_FIELDS);
        }
        if (sortDirection == null || !(sortDirection.equalsIgnoreCase("asc")
                || sortDirection.equalsIgnoreCase("desc"))) {
            throw new IllegalArgumentException("sortDirection повинен мати значення asc або desc.");
        }

        validateFilters(formParameters);
        List<Apartment> filtered = filter(formParameters);
        Comparator<Apartment> comparator = comparatorFor(sortBy);
        if (sortDirection.equalsIgnoreCase("desc")) {
            comparator = comparator.reversed();
        }
        filtered = filtered.stream().sorted(comparator).toList();
        return PageResponse.of(filtered, page, size);
    }

    private void validateFilters(ApartmentSearchParameters filters) {
        if (filters.getRooms() != null && filters.getRooms() < 1) {
            throw new IllegalArgumentException("Параметр rooms повинен бути не меншим за 1.");
        }
        if (filters.getMinPrice() != null && filters.getMinPrice().signum() < 0) {
            throw new IllegalArgumentException("Параметр minPrice не може бути від'ємним.");
        }
        if (filters.getMaxPrice() != null && filters.getMaxPrice().signum() < 0) {
            throw new IllegalArgumentException("Параметр maxPrice не може бути від'ємним.");
        }
        if (filters.getMinPrice() != null && filters.getMaxPrice() != null
                && filters.getMinPrice().compareTo(filters.getMaxPrice()) > 0) {
            throw new IllegalArgumentException("minPrice не може перевищувати maxPrice.");
        }
        if (filters.getMinArea() != null && filters.getMinArea() < 0) {
            throw new IllegalArgumentException("Параметр minArea не може бути від'ємним.");
        }
        if (filters.getMaxArea() != null && filters.getMaxArea() < 0) {
            throw new IllegalArgumentException("Параметр maxArea не може бути від'ємним.");
        }
        if (filters.getMinArea() != null && filters.getMaxArea() != null
                && filters.getMinArea() > filters.getMaxArea()) {
            throw new IllegalArgumentException("minArea не може перевищувати maxArea.");
        }
    }

    private List<Apartment> filter(ApartmentSearchParameters formParameters) {
        ApartmentSearchParameters parameters = searchParametersProvider.getObject();
        parameters.setLocation(formParameters.getLocation());
        parameters.setRooms(formParameters.getRooms());
        parameters.setMaxPrice(formParameters.getMaxPrice());
        parameters.setMinArea(formParameters.getMinArea());
        parameters.setMinPrice(formParameters.getMinPrice());
        parameters.setMaxArea(formParameters.getMaxArea());
        parameters.setFurnished(formParameters.getFurnished());

        return apartmentRepository.findAll().stream()
                .filter(apartment -> {
                    if (parameters.getLocation() != null && !parameters.getLocation().isBlank()) {
                        String query = parameters.getLocation().toLowerCase(Locale.ROOT);
                        boolean matches = apartment.getAddress().toLowerCase(Locale.ROOT).contains(query)
                                || apartment.getTitle().toLowerCase(Locale.ROOT).contains(query);
                        if (!matches) return false;
                    }
                    if (parameters.getRooms() != null && !parameters.getRooms().equals(apartment.getRooms())) {
                        return false;
                    }
                    if (parameters.getMaxPrice() != null
                            && apartment.getPrice().compareTo(parameters.getMaxPrice()) > 0) {
                        return false;
                    }
                    if (parameters.getMinPrice() != null
                            && apartment.getPrice().compareTo(parameters.getMinPrice()) < 0) {
                        return false;
                    }
                    if (parameters.getMinArea() != null && apartment.getArea() < parameters.getMinArea()) {
                        return false;
                    }
                    if (parameters.getMaxArea() != null && apartment.getArea() > parameters.getMaxArea()) {
                        return false;
                    }
                    return parameters.getFurnished() == null
                            || parameters.getFurnished() == apartment.isFurnished();
                })
                .toList();
    }

    private Comparator<Apartment> comparatorFor(String field) {
        return switch (field) {
            case "title" -> Comparator.comparing(Apartment::getTitle, String.CASE_INSENSITIVE_ORDER);
            case "address" -> Comparator.comparing(Apartment::getAddress, String.CASE_INSENSITIVE_ORDER);
            case "price" -> Comparator.comparing(Apartment::getPrice);
            case "rooms" -> Comparator.comparing(Apartment::getRooms);
            case "area" -> Comparator.comparing(Apartment::getArea);
            case "floor" -> Comparator.comparing(Apartment::getFloor);
            default -> Comparator.comparing(Apartment::getId);
        };
    }
}
