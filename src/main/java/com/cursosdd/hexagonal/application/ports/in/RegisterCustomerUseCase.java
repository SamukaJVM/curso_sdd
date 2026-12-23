package com.cursosdd.hexagonal.application.ports.in;

import com.cursosdd.hexagonal.application.domain.Customer;

public interface RegisterCustomerUseCase {

    Customer register(RegisterCustomerCommand command);

    record RegisterCustomerCommand(String name, String cpf, String zipCode) {
    }
}
