package com.cursosdd.hexagonal.adapters.in.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record RegisterCustomerRequest(
        @Schema(description = "Nome do cliente (3 a 100 caracteres)", example = "Maria da Silva")
        @NotBlank(message = "O campo name é obrigatório.") String name,
        @Schema(description = "CPF, com ou sem máscara", example = "123.456.789-09")
        @NotBlank(message = "O campo cpf é obrigatório.") String cpf,
        @Schema(description = "CEP, com ou sem máscara", example = "38400-000")
        @NotBlank(message = "O campo zipCode é obrigatório.") String zipCode) {
}
