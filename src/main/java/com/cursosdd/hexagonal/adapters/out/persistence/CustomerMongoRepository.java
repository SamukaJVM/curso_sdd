package com.cursosdd.hexagonal.adapters.out.persistence;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface CustomerMongoRepository extends MongoRepository<CustomerDocument, String> {

    boolean existsByCpf(String cpf);
}
