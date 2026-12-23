package com.cursosdd.hexagonal.application.domain.exception;

public class InvalidCustomerNameException extends RuntimeException {

    public InvalidCustomerNameException() {
        super("O nome deve ter entre 3 e 100 caracteres.");
    }
}
