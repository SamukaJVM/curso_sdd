package com.cursosdd.hexagonal.adapters.out.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "customers")
public record CustomerDocument(
        @Id String id,
        String name,
        @Indexed(unique = true) String cpf,
        AddressDocument address) {

    public record AddressDocument(String zipCode, String street, String neighborhood, String city, String state) {
    }
}
