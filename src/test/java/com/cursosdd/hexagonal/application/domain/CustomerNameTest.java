package com.cursosdd.hexagonal.application.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.cursosdd.hexagonal.application.domain.exception.InvalidCustomerNameException;
import org.junit.jupiter.api.Test;

class CustomerNameTest {

    @Test
    void acceptsBoundaryLengths() {
        assertThat(new CustomerName("abc").value()).isEqualTo("abc");
        assertThat(new CustomerName("a".repeat(100)).value()).hasSize(100);
    }

    @Test
    void trimsSurroundingSpaces() {
        assertThat(new CustomerName("  Maria  ").value()).isEqualTo("Maria");
    }

    @Test
    void rejectsTooShortTooLongAndNull() {
        assertThatThrownBy(() -> new CustomerName("ab")).isInstanceOf(InvalidCustomerNameException.class);
        assertThatThrownBy(() -> new CustomerName("a".repeat(101))).isInstanceOf(InvalidCustomerNameException.class);
        assertThatThrownBy(() -> new CustomerName("  ab  ")).isInstanceOf(InvalidCustomerNameException.class);
        assertThatThrownBy(() -> new CustomerName(null)).isInstanceOf(InvalidCustomerNameException.class);
    }
}
