package com.cursosdd.hexagonal.application.domain.exception;

public class InvalidCpfException extends RuntimeException {

    public InvalidCpfException() {
        super("CPF inválido.");
    }
}
