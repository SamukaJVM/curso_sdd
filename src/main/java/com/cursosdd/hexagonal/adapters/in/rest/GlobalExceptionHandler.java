package com.cursosdd.hexagonal.adapters.in.rest;

import com.cursosdd.hexagonal.application.domain.exception.AddressNotFoundException;
import com.cursosdd.hexagonal.application.domain.exception.AddressServiceUnavailableException;
import com.cursosdd.hexagonal.application.domain.exception.CpfAlreadyInUseException;
import com.cursosdd.hexagonal.application.domain.exception.InvalidCpfException;
import com.cursosdd.hexagonal.application.domain.exception.InvalidCustomerNameException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AddressNotFoundException.class)
    ProblemDetail handleAddressNotFound(AddressNotFoundException exception) {
        return problem(HttpStatus.NOT_FOUND, "Endereço não encontrado", exception.getMessage());
    }

    @ExceptionHandler(AddressServiceUnavailableException.class)
    ProblemDetail handleAddressServiceUnavailable(AddressServiceUnavailableException exception) {
        return problem(HttpStatus.SERVICE_UNAVAILABLE, "Serviço de endereços indisponível", exception.getMessage());
    }

    @ExceptionHandler(CpfAlreadyInUseException.class)
    ProblemDetail handleCpfAlreadyInUse(CpfAlreadyInUseException exception) {
        return problem(HttpStatus.CONFLICT, "CPF já cadastrado", exception.getMessage());
    }

    @ExceptionHandler({InvalidCpfException.class, InvalidCustomerNameException.class})
    ProblemDetail handleInvalidField(RuntimeException exception) {
        return problem(HttpStatus.BAD_REQUEST, "Dados inválidos", exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail handleValidation(MethodArgumentNotValidException exception) {
        String detail = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getDefaultMessage())
                .sorted()
                .reduce((first, second) -> first + " " + second)
                .orElse("Requisição inválida.");
        return problem(HttpStatus.BAD_REQUEST, "Dados inválidos", detail);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ProblemDetail handleUnreadableBody() {
        return problem(HttpStatus.BAD_REQUEST, "Dados inválidos", "Corpo da requisição ausente ou malformado.");
    }

    private ProblemDetail problem(HttpStatus status, String title, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        return problem;
    }
}
