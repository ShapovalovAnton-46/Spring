package com.example.apartmentrental.config;

public class RentalSettings {

    private final String currencyLabel;

    public RentalSettings(String currencyLabel) {
        this.currencyLabel = currencyLabel;
    }

    public String getCurrencyLabel() {
        return currencyLabel;
    }
}
