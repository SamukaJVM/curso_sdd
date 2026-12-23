package com.cursosdd.hexagonal.application.domain;

public record Customer(String id, CustomerName name, Cpf cpf, Address address) {

    public Customer withId(String newId) {
        return new Customer(newId, name, cpf, address);
    }
}
