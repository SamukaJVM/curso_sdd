package com.cursosdd.hexagonal.application.domain;

import com.cursosdd.hexagonal.application.domain.exception.InvalidCustomerNameException;

public record CustomerName(String value) {

    private static final int MIN_LENGTH = 3;
    private static final int MAX_LENGTH = 100;

    public CustomerName {
        if (value == null) {
            throw new InvalidCustomerNameException();
        }
        value = value.trim();
        if (value.length() < MIN_LENGTH || value.length() > MAX_LENGTH) {
            throw new InvalidCustomerNameException();
        }
    }
}
