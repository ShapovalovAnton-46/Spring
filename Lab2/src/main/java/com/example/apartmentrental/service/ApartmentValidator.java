package com.example.apartmentrental.service;

import com.example.apartmentrental.model.Apartment;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ApartmentValidator {

    public void validate(Apartment apartment) {
        if (apartment.getTitle() == null || apartment.getTitle().isBlank()) {
            throw new IllegalArgumentException("Вкажіть назву оголошення.");
        }
        if (apartment.getAddress() == null || apartment.getAddress().isBlank()) {
            throw new IllegalArgumentException("Вкажіть адресу квартири.");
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
