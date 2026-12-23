package com.cursosdd.hexagonal.application.domain.exception;

public class AddressNotFoundException extends RuntimeException {

    public AddressNotFoundException() {
        super("Endereço não encontrado para o CEP informado.");
    }
}
