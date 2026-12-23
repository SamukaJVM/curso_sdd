package com.cursosdd.hexagonal.adapters.in.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record CustomerResponse(
        String id,
        String name,
        @Schema(description = "CPF sempre mascarado", example = "***.456.789-**") String cpf,
        AddressResponse address) {
}
