package com.example.apartmentrental.model;

import java.math.BigDecimal;

public class ApartmentSearchParameters {

    private String location;
    private Integer rooms;
    private BigDecimal maxPrice;
    private Double minArea;

    public ApartmentSearchParameters() {
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Integer getRooms() {
        return rooms;
    }

    public void setRooms(Integer rooms) {
        this.rooms = rooms;
    }

    public BigDecimal getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(BigDecimal maxPrice) {
        this.maxPrice = maxPrice;
    }

    public Double getMinArea() {
        return minArea;
    }

    public void setMinArea(Double minArea) {
        this.minArea = minArea;
    }
}
