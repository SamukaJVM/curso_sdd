package com.cursosdd.hexagonal.application.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.cursosdd.hexagonal.application.domain.exception.InvalidCpfException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class CpfTest {

    @Test
    void acceptsMaskedAndUnmaskedValidCpf() {
        assertThat(Cpf.of("123.456.789-09").value()).isEqualTo("12345678909");
        assertThat(Cpf.of("12345678909")).isEqualTo(Cpf.of("123.456.789-09"));
    }

    @Test
    void masksValueInMaskedAndToString() {
        Cpf cpf = Cpf.of("12345678909");

        assertThat(cpf.masked()).isEqualTo("***.456.789-**");
        assertThat(cpf.toString()).isEqualTo("***.456.789-**").doesNotContain("12345678909");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"123", "12345678900", "11111111111", "1234567890a", "123.456.789-099", "12345678919"})
    void rejectsInvalidCpf(String raw) {
        assertThatThrownBy(() -> Cpf.of(raw)).isInstanceOf(InvalidCpfException.class);
    }

    @Test
    void acceptsCpfWhoseCheckDigitRemainderIsTen() {
        assertThat(Cpf.of("00000000191").value()).isEqualTo("00000000191");
        assertThat(Cpf.of("52998224725").value()).isEqualTo("52998224725");
    }

    @Test
    void equalsAndHashCodeUseValue() {
        Cpf cpf = Cpf.of("12345678909");

        assertThat(cpf).isEqualTo(cpf).hasSameHashCodeAs(Cpf.of("123.456.789-09")).isNotEqualTo("x");
    }
}
