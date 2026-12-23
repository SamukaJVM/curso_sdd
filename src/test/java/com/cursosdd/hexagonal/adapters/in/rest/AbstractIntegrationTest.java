package com.cursosdd.hexagonal.adapters.in.rest;

import com.cursosdd.hexagonal.adapters.out.persistence.CustomerMongoRepository;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import com.cursosdd.hexagonal.MongoTestContainerConfig;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;

@SpringBootTest
@AutoConfigureMockMvc
@Import(MongoTestContainerConfig.class)
abstract class AbstractIntegrationTest {

    protected static final String VALID_BODY = "{\"name\":\"Maria da Silva\",\"cpf\":\"123.456.789-09\",\"zipCode\":\"38400-000\"}";

    static final WireMockServer ADDRESS_API = new WireMockServer(WireMockConfiguration.options().dynamicPort());

    static {
        ADDRESS_API.start();
    }

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("address-api.url", ADDRESS_API::baseUrl);
        registry.add("address-api.timeout-ms", () -> 700);
    }

    @Autowired
    protected MockMvc mockMvc;
    @Autowired
    protected CustomerMongoRepository repository;

    @BeforeEach
    void resetState() {
        ADDRESS_API.resetAll();
        repository.deleteAll();
    }

    protected void stubAddress(String zipCode, String body) {
        ADDRESS_API.stubFor(get(urlEqualTo("/addresses/" + zipCode)).willReturn(
                aResponse().withStatus(200).withHeader("Content-Type", "application/json").withBody(body)));
    }
}
