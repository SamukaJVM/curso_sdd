package com.cursosdd.hexagonal.adapters.in.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cursosdd.hexagonal.adapters.out.persistence.CustomerDocument;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class RegisterCustomerIntegrationTest extends AbstractIntegrationTest {

    private static final String ADDRESS = "{\"street\":\"Rua Cacoal\",\"city\":\"Uberlândia\",\"state\":\"Minas Gerais\"}";

    @Test
    void registersCustomerAndPersistsDocument() throws Exception {
        stubAddress("38400000", ADDRESS);

        mockMvc.perform(post("/customers").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.name").value("Maria da Silva"))
                .andExpect(jsonPath("$.cpf").value("***.456.789-**"))
                .andExpect(jsonPath("$.address.zipCode").value("38400000"))
                .andExpect(jsonPath("$.address.street").value("Rua Cacoal"))
                .andExpect(jsonPath("$.address.city").value("Uberlândia"))
                .andExpect(jsonPath("$.address.state").value("Minas Gerais"));

        assertThat(repository.findAll()).singleElement()
                .extracting(CustomerDocument::cpf).isEqualTo("12345678909");
    }

    @Test
    void acceptsZipCodeAndCpfWithoutMask() throws Exception {
        stubAddress("38400000", ADDRESS);

        mockMvc.perform(post("/customers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Maria\",\"cpf\":\"12345678909\",\"zipCode\":\"38400000\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void registersAddressWithoutStreetUsingEmptyStreetAndNeighborhood() throws Exception {
        stubAddress("38400000", "{\"city\":\"Uberlândia\",\"state\":\"Minas Gerais\"}");

        mockMvc.perform(post("/customers").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.address.street").value(""))
                .andExpect(jsonPath("$.address.neighborhood").value(""));
    }
}
