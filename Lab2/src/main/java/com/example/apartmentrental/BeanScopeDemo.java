package com.example.apartmentrental;

import com.example.apartmentrental.config.RentalSettings;
import com.example.apartmentrental.model.ApartmentSearchParameters;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class BeanScopeDemo implements CommandLineRunner {

    private final ObjectProvider<RentalSettings> singletonProvider;
    private final ObjectProvider<ApartmentSearchParameters> prototypeProvider;

    public BeanScopeDemo(ObjectProvider<RentalSettings> singletonProvider,
                         ObjectProvider<ApartmentSearchParameters> prototypeProvider) {
        this.singletonProvider = singletonProvider;
        this.prototypeProvider = prototypeProvider;
    }

    @Override
    public void run(String... args) {
        boolean sameSingleton = singletonProvider.getObject() == singletonProvider.getObject();
        boolean differentPrototype = prototypeProvider.getObject() != prototypeProvider.getObject();

        System.out.println("Singleton: " + sameSingleton);
        System.out.println("Prototype: " + differentPrototype);
    }
}
