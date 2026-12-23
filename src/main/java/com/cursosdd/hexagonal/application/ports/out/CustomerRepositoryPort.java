package com.cursosdd.hexagonal.application.ports.out;

import com.cursosdd.hexagonal.application.domain.Cpf;
import com.cursosdd.hexagonal.application.domain.Customer;

public interface CustomerRepositoryPort {

    boolean existsByCpf(Cpf cpf);

    Customer save(Customer customer);
}
