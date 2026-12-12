package com.example.apartmentrental.config;

import com.example.apartmentrental.model.ApartmentSearchParameters;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

@Configuration
public class AppConfig {

    // Singleton: Spring creates one instance and reuses it.
    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_SINGLETON)
    public RentalSettings rentalSettings() {
        return new RentalSettings("грн/місяць");
    }

    // Prototype: Spring creates a new instance on every getObject() call.
    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    public ApartmentSearchParameters apartmentSearchParameters() {
        return new ApartmentSearchParameters();
    }
}
