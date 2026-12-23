package com.cursosdd.hexagonal.adapters.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.cursosdd.hexagonal.application.domain.Address;
import com.cursosdd.hexagonal.application.domain.Cpf;
import com.cursosdd.hexagonal.application.domain.Customer;
import com.cursosdd.hexagonal.application.domain.CustomerName;
import com.cursosdd.hexagonal.application.domain.ZipCode;
import com.cursosdd.hexagonal.application.domain.exception.CpfAlreadyInUseException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;

class CustomerMongoAdapterTest {

    private final CustomerMongoRepository repository = mock(CustomerMongoRepository.class);
    private final CustomerDocumentMapper mapper = new CustomerDocumentMapper();
    private final CustomerMongoAdapter adapter = new CustomerMongoAdapter(repository, mapper);
    private final Customer customer = new Customer(null, new CustomerName("Maria"), Cpf.of("12345678909"),
            new Address(new ZipCode("38400000"), "Rua Cacoal", "", "Uberlândia", "MG"));

    @Test
    void mapperRoundTripsCustomer() {
        CustomerDocument document = mapper.toDocument(customer.withId("id-1"));

        assertThat(document.cpf()).isEqualTo("12345678909");
        assertThat(document.address().zipCode()).isEqualTo("38400000");
        assertThat(mapper.toDomain(document)).isEqualTo(customer.withId("id-1"));
    }

    @Test
    void savesAndReturnsCustomerWithGeneratedId() {
        when(repository.save(any(CustomerDocument.class))).thenReturn(mapper.toDocument(customer.withId("id-1")));

        assertThat(adapter.save(customer).id()).isEqualTo("id-1");
    }

    @Test
    void translatesDuplicateKeyToCpfAlreadyInUse() {
        when(repository.save(any(CustomerDocument.class))).thenThrow(new DuplicateKeyException("dup"));

        assertThatThrownBy(() -> adapter.save(customer))
                .isInstanceOf(CpfAlreadyInUseException.class)
                .hasMessageContaining("***.456.789-**");
    }

    @Test
    void delegatesExistsByCpfUsingDigitsOnly() {
        when(repository.existsByCpf("12345678909")).thenReturn(true);

        assertThat(adapter.existsByCpf(Cpf.of("123.456.789-09"))).isTrue();
    }
}
