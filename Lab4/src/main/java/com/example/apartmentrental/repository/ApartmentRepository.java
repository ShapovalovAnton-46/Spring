package com.example.apartmentrental.repository;

import com.example.apartmentrental.model.Apartment;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class ApartmentRepository {

    // Fake repository: all data is stored in memory and is lost after restart.
    private final Map<Long, Apartment> apartments = new LinkedHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(0);

    public ApartmentRepository() {
        save(new Apartment(null, "Затишна квартира біля парку",
                "Київ, вул. Хрещатик, 10", "Світла квартира з меблями та технікою.",
                new BigDecimal("15000"), 2, 52.5, 4, true));

        save(new Apartment(null, "Однокімнатна квартира",
                "Київ, вул. Січових Стрільців, 25", "Поруч зупинка та магазини.",
                new BigDecimal("11000"), 1, 38.0, 7, true));

        save(new Apartment(null, "Простора квартира для сім'ї",
                "Бровари, вул. Київська, 5", "Три кімнати, окрема кухня, балкон.",
                new BigDecimal("18000"), 3, 76.0, 3, false));
    }

    public synchronized List<Apartment> findAll() {
        return new ArrayList<>(apartments.values());
    }

    public synchronized Optional<Apartment> findById(Long id) {
        return Optional.ofNullable(apartments.get(id));
    }

    public synchronized Apartment save(Apartment apartment) {
        if (apartment.getId() == null) {
            apartment.setId(idSequence.incrementAndGet());
        } else {
            idSequence.accumulateAndGet(apartment.getId(), Math::max);
        }

        apartments.put(apartment.getId(), apartment);
        return apartment;
    }

    public synchronized void deleteById(Long id) {
        apartments.remove(id);
    }
}
