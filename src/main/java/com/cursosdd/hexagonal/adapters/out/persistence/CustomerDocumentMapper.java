package com.cursosdd.hexagonal.adapters.out.persistence;

import com.cursosdd.hexagonal.adapters.out.persistence.CustomerDocument.AddressDocument;
import com.cursosdd.hexagonal.application.domain.Address;
import com.cursosdd.hexagonal.application.domain.Cpf;
import com.cursosdd.hexagonal.application.domain.Customer;
import com.cursosdd.hexagonal.application.domain.CustomerName;
import com.cursosdd.hexagonal.application.domain.ZipCode;
import org.springframework.stereotype.Component;

@Component
public class CustomerDocumentMapper {

    public CustomerDocument toDocument(Customer customer) {
        Address address = customer.address();
        return new CustomerDocument(
                customer.id(),
                customer.name().value(),
                customer.cpf().value(),
                new AddressDocument(address.zipCode().value(), address.street(), address.neighborhood(),
                        address.city(), address.state()));
    }

    public Customer toDomain(CustomerDocument document) {
        AddressDocument address = document.address();
        return new Customer(
                document.id(),
                new CustomerName(document.name()),
                Cpf.of(document.cpf()),
                new Address(new ZipCode(address.zipCode()), address.street(), address.neighborhood(),
                        address.city(), address.state()));
    }
}
