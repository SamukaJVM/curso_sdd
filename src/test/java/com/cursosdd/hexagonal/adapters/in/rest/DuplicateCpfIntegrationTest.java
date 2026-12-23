package com.cursosdd.hexagonal.adapters.in.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class DuplicateCpfIntegrationTest extends AbstractIntegrationTest {

    private static final String ADDRESS = "{\"street\":\"Rua Cacoal\",\"city\":\"Uberlândia\",\"state\":\"MG\"}";

    @Test
    void rejectsSecondRegistrationWithAndWithoutMask() throws Exception {
        stubAddress("38400000", ADDRESS);
        mockMvc.perform(post("/customers").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/customers").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isConflict())
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("12345678909"))));
        mockMvc.perform(post("/customers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Outra\",\"cpf\":\"12345678909\",\"zipCode\":\"38400000\"}"))
                .andExpect(status().isConflict());

        assertThat(repository.count()).isEqualTo(1);
    }

    @Test
    void allowsOnlyOneRegistrationUnderConcurrency() throws Exception {
        stubAddress("38400000", ADDRESS);
        int requests = 8;
        ExecutorService pool = Executors.newFixedThreadPool(requests);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Integer>> results = new ArrayList<>();
        for (int i = 0; i < requests; i++) {
            Callable<Integer> call = () -> {
                start.await();
                return mockMvc.perform(post("/customers").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                        .andReturn().getResponse().getStatus();
            };
            results.add(pool.submit(call));
        }
        start.countDown();

        List<Integer> statuses = new ArrayList<>();
        for (Future<Integer> result : results) {
            statuses.add(result.get());
        }
        pool.shutdown();

        assertThat(statuses).filteredOn(code -> code == 201).hasSize(1);
        assertThat(statuses).filteredOn(code -> code == 409).hasSize(requests - 1);
        assertThat(repository.count()).isEqualTo(1);
    }
}
