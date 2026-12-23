package com.cursosdd.hexagonal.application.domain.exception;

public class AddressServiceUnavailableException extends RuntimeException {

    public AddressServiceUnavailableException(Throwable cause) {
        super("Serviço de endereços indisponível. Tente novamente mais tarde.", cause);
    }
}
