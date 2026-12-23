package com.cursosdd.hexagonal.adapters.in.rest.dto;

public record AddressResponse(String zipCode, String street, String neighborhood, String city, String state) {
}
