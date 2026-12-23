package com.cursosdd.hexagonal.application.domain;

import com.cursosdd.hexagonal.application.domain.exception.AddressNotFoundException;

public record ZipCode(String value) {

    public ZipCode {
        if (value == null) {
            throw new AddressNotFoundException();
        }
        value = value.trim().replaceAll("[.\\-]", "");
        if (!value.matches("\\d{8}")) {
            throw new AddressNotFoundException();
        }
    }
}
