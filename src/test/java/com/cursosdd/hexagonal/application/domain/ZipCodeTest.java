package com.cursosdd.hexagonal.application.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.cursosdd.hexagonal.application.domain.exception.AddressNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class ZipCodeTest {

    @Test
    void normalizesMaskedAndUnmaskedValues() {
        assertThat(new ZipCode("38400-000").value()).isEqualTo("38400000");
        assertThat(new ZipCode("38400000").value()).isEqualTo("38400000");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"1234567", "123456789", "1234567a", "abcdefgh"})
    void rejectsMalformedZipCode(String raw) {
        assertThatThrownBy(() -> new ZipCode(raw)).isInstanceOf(AddressNotFoundException.class);
    }
}
