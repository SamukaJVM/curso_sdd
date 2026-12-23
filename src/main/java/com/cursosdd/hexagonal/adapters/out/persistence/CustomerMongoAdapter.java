package com.cursosdd.hexagonal.adapters.out.persistence;

import com.cursosdd.hexagonal.application.domain.Cpf;
import com.cursosdd.hexagonal.application.domain.Customer;
import com.cursosdd.hexagonal.application.domain.exception.CpfAlreadyInUseException;
import com.cursosdd.hexagonal.application.ports.out.CustomerRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;

@Component
public class CustomerMongoAdapter implements CustomerRepositoryPort {

    private static final Logger LOGGER = LoggerFactory.getLogger(CustomerMongoAdapter.class);

    private final CustomerMongoRepository repository;
    private final CustomerDocumentMapper mapper;

    public CustomerMongoAdapter(CustomerMongoRepository repository, CustomerDocumentMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public boolean existsByCpf(Cpf cpf) {
        return repository.existsByCpf(cpf.value());
    }

    @Override
    public Customer save(Customer customer) {
        try {
            return mapper.toDomain(repository.save(mapper.toDocument(customer)));
        } catch (DuplicateKeyException exception) {
            LOGGER.info("Duplicate key while saving customer with cpf {}", customer.cpf().masked());
            throw new CpfAlreadyInUseException(customer.cpf().masked());
        }
    }
}
