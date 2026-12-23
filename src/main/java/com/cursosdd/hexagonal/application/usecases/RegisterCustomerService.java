package com.cursosdd.hexagonal.application.usecases;

import com.cursosdd.hexagonal.application.domain.Address;
import com.cursosdd.hexagonal.application.domain.Cpf;
import com.cursosdd.hexagonal.application.domain.Customer;
import com.cursosdd.hexagonal.application.domain.CustomerName;
import com.cursosdd.hexagonal.application.domain.ZipCode;
import com.cursosdd.hexagonal.application.domain.exception.CpfAlreadyInUseException;
import com.cursosdd.hexagonal.application.ports.in.RegisterCustomerUseCase;
import com.cursosdd.hexagonal.application.ports.out.CustomerRepositoryPort;
import com.cursosdd.hexagonal.application.ports.out.FindAddressByZipCodePort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RegisterCustomerService implements RegisterCustomerUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(RegisterCustomerService.class);

    private final FindAddressByZipCodePort findAddressByZipCode;
    private final CustomerRepositoryPort customerRepository;

    public RegisterCustomerService(FindAddressByZipCodePort findAddressByZipCode,
                                   CustomerRepositoryPort customerRepository) {
        this.findAddressByZipCode = findAddressByZipCode;
        this.customerRepository = customerRepository;
    }

    @Override
    public Customer register(RegisterCustomerCommand command) {
        Cpf cpf = Cpf.of(command.cpf());
        CustomerName name = new CustomerName(command.name());
        ZipCode zipCode = new ZipCode(command.zipCode());

        rejectIfCpfIsInUse(cpf);
        Address address = findAddressByZipCode.findByZipCode(zipCode);
        Customer saved = customerRepository.save(new Customer(null, name, cpf, address));

        LOGGER.info("Customer registered with cpf {}", cpf.masked());
        return saved;
    }

    private void rejectIfCpfIsInUse(Cpf cpf) {
        if (customerRepository.existsByCpf(cpf)) {
            throw new CpfAlreadyInUseException(cpf.masked());
        }
    }
}
