package com.cursosdd.hexagonal.application.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CustomerTest {

    @Test
    void withIdReturnsCopyWithGivenId() {
        Address address = new Address(new ZipCode("38400000"), "Rua", "", "Uberlândia", "MG");
        Customer customer = new Customer(null, new CustomerName("Maria"), Cpf.of("12345678909"), address);

        Customer saved = customer.withId("abc");

        assertThat(customer.id()).isNull();
        assertThat(saved.id()).isEqualTo("abc");
        assertThat(saved.cpf()).isEqualTo(customer.cpf());
        assertThat(saved.address()).isEqualTo(address);
    }
}
