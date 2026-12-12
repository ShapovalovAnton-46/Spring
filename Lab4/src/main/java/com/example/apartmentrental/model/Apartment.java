package com.example.apartmentrental.model;

import java.math.BigDecimal;

public class Apartment {

    private Long id;
    private String title;
    private String address;
    private String description;
    private BigDecimal price;
    private Integer rooms;
    private Double area;
    private Integer floor;
    private boolean furnished;

    public Apartment() {
    }

    public Apartment(Long id, String title, String address, String description,
                     BigDecimal price, Integer rooms, Double area,
                     Integer floor, boolean furnished) {
        this.id = id;
        this.title = title;
        this.address = address;
        this.description = description;
        this.price = price;
        this.rooms = rooms;
        this.area = area;
        this.floor = floor;
        this.furnished = furnished;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getRooms() {
        return rooms;
    }

    public void setRooms(Integer rooms) {
        this.rooms = rooms;
    }

    public Double getArea() {
        return area;
    }

    public void setArea(Double area) {
        this.area = area;
    }

    public Integer getFloor() {
        return floor;
    }

    public void setFloor(Integer floor) {
        this.floor = floor;
    }

    public boolean isFurnished() {
        return furnished;
    }

    public void setFurnished(boolean furnished) {
        this.furnished = furnished;
    }
}
