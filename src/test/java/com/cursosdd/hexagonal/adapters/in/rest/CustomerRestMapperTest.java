package com.cursosdd.hexagonal.adapters.in.rest;

import static org.assertj.core.api.Assertions.assertThat;

import com.cursosdd.hexagonal.adapters.in.rest.dto.CustomerResponse;
import com.cursosdd.hexagonal.adapters.in.rest.dto.RegisterCustomerRequest;
import com.cursosdd.hexagonal.application.domain.Address;
import com.cursosdd.hexagonal.application.domain.Cpf;
import com.cursosdd.hexagonal.application.domain.Customer;
import com.cursosdd.hexagonal.application.domain.CustomerName;
import com.cursosdd.hexagonal.application.domain.ZipCode;
import com.cursosdd.hexagonal.application.ports.in.RegisterCustomerUseCase.RegisterCustomerCommand;
import org.junit.jupiter.api.Test;

class CustomerRestMapperTest {

    private final CustomerRestMapper mapper = new CustomerRestMapper();

    @Test
    void mapsRequestToCommand() {
        RegisterCustomerCommand command =
                mapper.toCommand(new RegisterCustomerRequest("Maria", "123.456.789-09", "38400-000"));

        assertThat(command).isEqualTo(new RegisterCustomerCommand("Maria", "123.456.789-09", "38400-000"));
    }

    @Test
    void mapsCustomerToResponseWithMaskedCpf() {
        Customer customer = new Customer("id-1", new CustomerName("Maria"), Cpf.of("12345678909"),
                new Address(new ZipCode("38400000"), "Rua Cacoal", "", "Uberlândia", "Minas Gerais"));

        CustomerResponse response = mapper.toResponse(customer);

        assertThat(response.cpf()).isEqualTo("***.456.789-**");
        assertThat(response.id()).isEqualTo("id-1");
        assertThat(response.address().zipCode()).isEqualTo("38400000");
        assertThat(response.address().city()).isEqualTo("Uberlândia");
    }
}
