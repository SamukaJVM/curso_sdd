package com.cursosdd.hexagonal.adapters.in.rest;

import com.cursosdd.hexagonal.adapters.in.rest.dto.CustomerResponse;
import com.cursosdd.hexagonal.adapters.in.rest.dto.RegisterCustomerRequest;
import com.cursosdd.hexagonal.application.ports.in.RegisterCustomerUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CustomerController {

    private final RegisterCustomerUseCase registerCustomer;
    private final CustomerRestMapper mapper;

    public CustomerController(RegisterCustomerUseCase registerCustomer, CustomerRestMapper mapper) {
        this.registerCustomer = registerCustomer;
        this.mapper = mapper;
    }

    @PostMapping("/customers")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastra um cliente com endereço obtido pelo CEP")
    @ApiResponse(responseCode = "201", description = "Cliente cadastrado")
    @ApiResponse(responseCode = "400", description = "Campo ausente, CPF inválido ou nome fora de 3 a 100 caracteres")
    @ApiResponse(responseCode = "404", description = "Endereço não encontrado para o CEP")
    @ApiResponse(responseCode = "409", description = "CPF já está em uso")
    @ApiResponse(responseCode = "503", description = "Serviço de endereços indisponível")
    public CustomerResponse register(@Valid @RequestBody RegisterCustomerRequest request) {
        return mapper.toResponse(registerCustomer.register(mapper.toCommand(request)));
    }
}
