package com.cursosdd.hexagonal.application.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.cursosdd.hexagonal.application.domain.exception.AddressNotFoundException;
import org.junit.jupiter.api.Test;

class AddressTest {

    private final ZipCode zipCode = new ZipCode("38400000");

    @Test
    void keepsAllFields() {
        Address address = new Address(zipCode, "Rua Cacoal", "Centro", "Uberlândia", "Minas Gerais");

        assertThat(address.street()).isEqualTo("Rua Cacoal");
        assertThat(address.neighborhood()).isEqualTo("Centro");
    }

    @Test
    void turnsMissingStreetAndNeighborhoodIntoEmptyText() {
        Address address = new Address(zipCode, null, null, "Uberlândia", "Minas Gerais");

        assertThat(address.street()).isEmpty();
        assertThat(address.neighborhood()).isEmpty();
    }

    @Test
    void requiresCityAndState() {
        assertThatThrownBy(() -> new Address(zipCode, "Rua", "", null, "MG")).isInstanceOf(AddressNotFoundException.class);
        assertThatThrownBy(() -> new Address(zipCode, "Rua", "", " ", "MG")).isInstanceOf(AddressNotFoundException.class);
        assertThatThrownBy(() -> new Address(zipCode, "Rua", "", "Uberlândia", null)).isInstanceOf(AddressNotFoundException.class);
        assertThatThrownBy(() -> new Address(zipCode, "Rua", "", "Uberlândia", "")).isInstanceOf(AddressNotFoundException.class);
    }
}
