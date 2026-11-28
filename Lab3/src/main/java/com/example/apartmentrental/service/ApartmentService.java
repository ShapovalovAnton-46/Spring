package com.example.apartmentrental.service;

import com.example.apartmentrental.config.RentalSettings;
import com.example.apartmentrental.model.Apartment;
import com.example.apartmentrental.model.ApartmentSearchParameters;
import com.example.apartmentrental.repository.ApartmentRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class ApartmentService {

    private final ApartmentRepository apartmentRepository;
    private final ObjectProvider<ApartmentSearchParameters> searchParametersProvider;

    // Field injection (@Autowired directly into a field).
    @Autowired
    private ApartmentValidator apartmentValidator;

    private RentalSettings rentalSettings;

    // Constructor injection.
    public ApartmentService(ApartmentRepository apartmentRepository,
                            ObjectProvider<ApartmentSearchParameters> searchParametersProvider) {
        this.apartmentRepository = apartmentRepository;
        this.searchParametersProvider = searchParametersProvider;
    }

    // Setter injection.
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

    public Apartment save(Apartment apartment) {
        apartmentValidator.validate(apartment);

        if (apartment.getId() != null && apartmentRepository.findById(apartment.getId()).isEmpty()) {
            throw new IllegalArgumentException("Квартиру не знайдено.");
        }

        return apartmentRepository.save(apartment);
    }

    public void delete(Long id) {
        apartmentRepository.deleteById(id);
    }

    public String getCurrencyLabel() {
        return rentalSettings.getCurrencyLabel();
    }

    public List<Apartment> search(ApartmentSearchParameters formParameters) {
        // Get a fresh Prototype bean for every search operation.
        ApartmentSearchParameters parameters = searchParametersProvider.getObject();
        parameters.setLocation(formParameters.getLocation());
        parameters.setRooms(formParameters.getRooms());
        parameters.setMaxPrice(formParameters.getMaxPrice());
        parameters.setMinArea(formParameters.getMinArea());

        return apartmentRepository.findAll().stream()
                .filter(apartment -> {
                    if (parameters.getLocation() != null && !parameters.getLocation().isBlank()) {
                        String query = parameters.getLocation().toLowerCase(Locale.ROOT);
                        boolean locationMatches = apartment.getAddress().toLowerCase(Locale.ROOT).contains(query)
                                || apartment.getTitle().toLowerCase(Locale.ROOT).contains(query);
                        if (!locationMatches) {
                            return false;
                        }
                    }

                    if (parameters.getRooms() != null
                            && !parameters.getRooms().equals(apartment.getRooms())) {
                        return false;
                    }

                    if (parameters.getMaxPrice() != null
                            && apartment.getPrice().compareTo(parameters.getMaxPrice()) > 0) {
                        return false;
                    }

                    return parameters.getMinArea() == null
                            || apartment.getArea() >= parameters.getMinArea();
                })
                .toList();
    }
}
