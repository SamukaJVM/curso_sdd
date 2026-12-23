package com.cursosdd.hexagonal.config;

import feign.Request;
import feign.Retryer;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

public class FeignConfig {

    @Bean
    Request.Options addressApiOptions(@Value("${address-api.timeout-ms}") long timeoutMs) {
        return new Request.Options(timeoutMs, TimeUnit.MILLISECONDS, timeoutMs, TimeUnit.MILLISECONDS, true);
    }

    @Bean
    Retryer addressApiRetryer() {
        return Retryer.NEVER_RETRY;
    }
}
