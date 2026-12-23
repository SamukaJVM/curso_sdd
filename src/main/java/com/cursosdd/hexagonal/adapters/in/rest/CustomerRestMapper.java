package com.cursosdd.hexagonal.adapters.in.rest;

import com.cursosdd.hexagonal.adapters.in.rest.dto.AddressResponse;
import com.cursosdd.hexagonal.adapters.in.rest.dto.CustomerResponse;
import com.cursosdd.hexagonal.adapters.in.rest.dto.RegisterCustomerRequest;
import com.cursosdd.hexagonal.application.domain.Address;
import com.cursosdd.hexagonal.application.domain.Customer;
import com.cursosdd.hexagonal.application.ports.in.RegisterCustomerUseCase.RegisterCustomerCommand;
import org.springframework.stereotype.Component;

@Component
public class CustomerRestMapper {

    public RegisterCustomerCommand toCommand(RegisterCustomerRequest request) {
        return new RegisterCustomerCommand(request.name(), request.cpf(), request.zipCode());
    }

    public CustomerResponse toResponse(Customer customer) {
        Address address = customer.address();
        return new CustomerResponse(
                customer.id(),
                customer.name().value(),
                customer.cpf().masked(),
                new AddressResponse(address.zipCode().value(), address.street(), address.neighborhood(),
                        address.city(), address.state()));
    }
}
