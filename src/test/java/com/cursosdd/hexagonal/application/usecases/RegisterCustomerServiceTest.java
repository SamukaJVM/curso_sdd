package com.cursosdd.hexagonal.application.usecases;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.cursosdd.hexagonal.application.domain.Address;
import com.cursosdd.hexagonal.application.domain.Cpf;
import com.cursosdd.hexagonal.application.domain.Customer;
import com.cursosdd.hexagonal.application.domain.ZipCode;
import com.cursosdd.hexagonal.application.domain.exception.AddressNotFoundException;
import com.cursosdd.hexagonal.application.domain.exception.CpfAlreadyInUseException;
import com.cursosdd.hexagonal.application.domain.exception.InvalidCpfException;
import com.cursosdd.hexagonal.application.domain.exception.InvalidCustomerNameException;
import com.cursosdd.hexagonal.application.ports.in.RegisterCustomerUseCase.RegisterCustomerCommand;
import com.cursosdd.hexagonal.application.ports.out.CustomerRepositoryPort;
import com.cursosdd.hexagonal.application.ports.out.FindAddressByZipCodePort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RegisterCustomerServiceTest {

    private static final String VALID_CPF = "123.456.789-09";

    @Mock
    private FindAddressByZipCodePort findAddress;
    @Mock
    private CustomerRepositoryPort repository;
    @InjectMocks
    private RegisterCustomerService service;

    @Test
    void registersCustomerWithAddressFoundByZipCode() {
        Address address = new Address(new ZipCode("38400000"), "Rua Cacoal", "", "Uberlândia", "Minas Gerais");
        when(repository.existsByCpf(Cpf.of(VALID_CPF))).thenReturn(false);
        when(findAddress.findByZipCode(new ZipCode("38400-000"))).thenReturn(address);
        when(repository.save(any(Customer.class))).thenAnswer(call -> ((Customer) call.getArgument(0)).withId("id-1"));

        Customer saved = service.register(new RegisterCustomerCommand("  Maria da Silva ", VALID_CPF, "38400-000"));

        assertThat(saved.id()).isEqualTo("id-1");
        assertThat(saved.name().value()).isEqualTo("Maria da Silva");
        assertThat(saved.cpf().value()).isEqualTo("12345678909");
        assertThat(saved.address()).isEqualTo(address);
    }

    @Test
    void rejectsMalformedZipCodeWithoutCallingPorts() {
        assertThatThrownBy(() -> service.register(new RegisterCustomerCommand("Maria", VALID_CPF, "123")))
                .isInstanceOf(AddressNotFoundException.class);

        verifyNoInteractions(findAddress, repository);
    }

    @Test
    void rejectsDuplicatedCpfWithoutLookingUpAddressOrSaving() {
        when(repository.existsByCpf(Cpf.of(VALID_CPF))).thenReturn(true);

        assertThatThrownBy(() -> service.register(new RegisterCustomerCommand("Maria", VALID_CPF, "38400000")))
                .isInstanceOf(CpfAlreadyInUseException.class)
                .hasMessageContaining("***.456.789-**")
                .hasMessageNotContaining("12345678909");

        verifyNoInteractions(findAddress);
        verify(repository).existsByCpf(Cpf.of(VALID_CPF));
    }

    @Test
    void reportsInvalidCpfBeforeInvalidZipCodeAndCallsNoPort() {
        assertThatThrownBy(() -> service.register(new RegisterCustomerCommand("Maria", "111", "abc")))
                .isInstanceOf(InvalidCpfException.class);

        verifyNoInteractions(findAddress, repository);
    }

    @Test
    void rejectsInvalidNameWithoutCallingPorts() {
        assertThatThrownBy(() -> service.register(new RegisterCustomerCommand("Ma", VALID_CPF, "38400000")))
                .isInstanceOf(InvalidCustomerNameException.class);

        verifyNoInteractions(findAddress, repository);
    }
}
