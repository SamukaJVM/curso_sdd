package com.cursosdd.hexagonal.application.domain;

import com.cursosdd.hexagonal.application.domain.exception.AddressNotFoundException;

public record Address(ZipCode zipCode, String street, String neighborhood, String city, String state) {

    public Address {
        if (isBlank(city) || isBlank(state)) {
            throw new AddressNotFoundException();
        }
        street = street == null ? "" : street;
        neighborhood = neighborhood == null ? "" : neighborhood;
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}
