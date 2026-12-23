package com.cursosdd.hexagonal.config;

import com.cursosdd.hexagonal.application.ports.in.RegisterCustomerUseCase;
import com.cursosdd.hexagonal.application.ports.out.CustomerRepositoryPort;
import com.cursosdd.hexagonal.application.ports.out.FindAddressByZipCodePort;
import com.cursosdd.hexagonal.application.usecases.RegisterCustomerService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {

    @Bean
    RegisterCustomerUseCase registerCustomerUseCase(FindAddressByZipCodePort findAddressByZipCode,
                                                    CustomerRepositoryPort customerRepository) {
        return new RegisterCustomerService(findAddressByZipCode, customerRepository);
    }
}
