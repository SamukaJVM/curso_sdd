package com.cursosdd.hexagonal.adapters.in.rest;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class AddressFailureIntegrationTest extends AbstractIntegrationTest {

    @Test
    void returnsNotFoundForUnknownZipCode() throws Exception {
        ADDRESS_API.stubFor(get(urlEqualTo("/addresses/38400000")).willReturn(aResponse().withStatus(404)));

        mockMvc.perform(post("/customers").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isNotFound());

        assertThat(repository.count()).isZero();
    }

    @Test
    void returnsNotFoundForMalformedZipCodeWithoutCallingAddressApi() throws Exception {
        mockMvc.perform(post("/customers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Maria\",\"cpf\":\"12345678909\",\"zipCode\":\"123\"}"))
                .andExpect(status().isNotFound());

        assertThat(ADDRESS_API.getAllServeEvents()).isEmpty();
    }

    @Test
    void returnsServiceUnavailableOnServerError() throws Exception {
        ADDRESS_API.stubFor(get(urlEqualTo("/addresses/38400000")).willReturn(aResponse().withStatus(500)));

        mockMvc.perform(post("/customers").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isServiceUnavailable());

        assertThat(repository.count()).isZero();
    }

    @Test
    void returnsServiceUnavailableOnTimeoutWithoutRetry() throws Exception {
        ADDRESS_API.stubFor(get(urlEqualTo("/addresses/38400000")).willReturn(
                aResponse().withStatus(200).withFixedDelay(2000)
                        .withBody("{\"city\":\"Uberlândia\",\"state\":\"MG\"}")));

        mockMvc.perform(post("/customers").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isServiceUnavailable());

        ADDRESS_API.verify(1, getRequestedFor(urlEqualTo("/addresses/38400000")));
        assertThat(repository.count()).isZero();
    }
}
