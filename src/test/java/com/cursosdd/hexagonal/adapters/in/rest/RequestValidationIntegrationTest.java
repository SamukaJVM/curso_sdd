package com.cursosdd.hexagonal.adapters.in.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.springframework.http.MediaType;

class RequestValidationIntegrationTest extends AbstractIntegrationTest {

    static Stream<String> invalidBodies() {
        return Stream.of(
            "{\"name\":\"Maria\",\"cpf\":\"111.111.111-11\",\"zipCode\":\"38400000\"}",
            "{\"name\":\"Maria\",\"cpf\":\"12345678900\",\"zipCode\":\"abc\"}",
            "{\"name\":\"Ma\",\"cpf\":\"12345678909\",\"zipCode\":\"38400000\"}",
            "{\"name\":\"" + "a".repeat(101) + "\",\"cpf\":\"12345678909\",\"zipCode\":\"38400000\"}",
            "{\"cpf\":\"12345678909\",\"zipCode\":\"38400000\"}",
            "{\"name\":\"Maria\",\"cpf\":\"\",\"zipCode\":\"38400000\"}",
            "{\"name\":\"Maria\",\"cpf\":\"12345678909\"}",
            "{}",
            "not-json");
    }

    @ParameterizedTest
    @MethodSource("invalidBodies")
    void rejectsInvalidRequestsWithoutCallingAddressApi(String body) throws Exception {
        mockMvc.perform(post("/customers").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(not(containsString("12345678900"))));

        assertThat(ADDRESS_API.getAllServeEvents()).isEmpty();
        assertThat(repository.count()).isZero();
    }

    @Test
    void doesNotEchoFullCpfInResponse() throws Exception {
        mockMvc.perform(post("/customers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Maria\",\"cpf\":\"111.111.111-11\",\"zipCode\":\"38400000\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(not(containsString("111.111.111-11"))));
    }
}
