package com.example.apartmentrental.service;

import com.example.apartmentrental.model.Apartment;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ApartmentValidator {

    public void validate(Apartment apartment) {
        if (apartment == null) {
            throw new IllegalArgumentException("Тіло запиту повинно містити JSON-об'єкт квартири.");
        }
        if (apartment.getTitle() == null || apartment.getTitle().isBlank()) {
            throw new IllegalArgumentException("Вкажіть назву оголошення.");
        }
        if (apartment.getTitle().length() > 100) {
            throw new IllegalArgumentException("Назва оголошення не повинна перевищувати 100 символів.");
        }
        if (apartment.getAddress() == null || apartment.getAddress().isBlank()) {
            throw new IllegalArgumentException("Вкажіть адресу квартири.");
        }
        if (apartment.getAddress().length() > 150) {
            throw new IllegalArgumentException("Адреса не повинна перевищувати 150 символів.");
        }
        if (apartment.getDescription() != null && apartment.getDescription().length() > 1000) {
            throw new IllegalArgumentException("Опис не повинен перевищувати 1000 символів.");
        }
        if (apartment.getPrice() == null
                || apartment.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Ціна повинна бути більшою за нуль.");
        }
        if (apartment.getRooms() == null || apartment.getRooms() < 1) {
            throw new IllegalArgumentException("Кількість кімнат повинна бути не меншою за 1.");
        }
        if (apartment.getArea() == null || apartment.getArea() <= 0) {
            throw new IllegalArgumentException("Площа повинна бути більшою за нуль.");
        }
        if (apartment.getFloor() == null || apartment.getFloor() < 0) {
            throw new IllegalArgumentException("Поверх не може бути від'ємним.");
        }
    }
}
