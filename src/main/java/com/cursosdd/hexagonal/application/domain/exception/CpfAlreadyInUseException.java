package com.cursosdd.hexagonal.application.domain.exception;

public class CpfAlreadyInUseException extends RuntimeException {

    public CpfAlreadyInUseException(String maskedCpf) {
        super("CPF já cadastrado: " + maskedCpf + ".");
    }
}
