package com.cursosdd.hexagonal.adapters.in.rest;

import static org.assertj.core.api.Assertions.assertThat;

import com.cursosdd.hexagonal.application.domain.exception.AddressNotFoundException;
import com.cursosdd.hexagonal.application.domain.exception.AddressServiceUnavailableException;
import com.cursosdd.hexagonal.application.domain.exception.CpfAlreadyInUseException;
import com.cursosdd.hexagonal.application.domain.exception.InvalidCpfException;
import com.cursosdd.hexagonal.application.domain.exception.InvalidCustomerNameException;
import org.junit.jupiter.api.Test;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void mapsDomainExceptionsToStatuses() {
        assertThat(handler.handleAddressNotFound(new AddressNotFoundException()).getStatus()).isEqualTo(404);
        assertThat(handler.handleAddressServiceUnavailable(new AddressServiceUnavailableException(null)).getStatus())
                .isEqualTo(503);
        assertThat(handler.handleInvalidField(new InvalidCpfException()).getStatus()).isEqualTo(400);
        assertThat(handler.handleInvalidField(new InvalidCustomerNameException()).getStatus()).isEqualTo(400);
        assertThat(handler.handleUnreadableBody().getStatus()).isEqualTo(400);
    }

    @Test
    void keepsCpfMaskedInConflictDetail() {
        ProblemDetail problem = handler.handleCpfAlreadyInUse(new CpfAlreadyInUseException("***.456.789-**"));

        assertThat(problem.getStatus()).isEqualTo(409);
        assertThat(problem.getDetail()).contains("***.456.789-**");
    }

    @Test
    void joinsFieldErrorsInValidationDetail() throws NoSuchMethodException {
        BeanPropertyBindingResult result = new BeanPropertyBindingResult(new Object(), "request");
        result.addError(new FieldError("request", "name", "O campo name é obrigatório."));
        result.addError(new FieldError("request", "cpf", "O campo cpf é obrigatório."));
        var parameter = new org.springframework.core.MethodParameter(
                GlobalExceptionHandlerTest.class.getDeclaredMethod("joinsFieldErrorsInValidationDetail"), -1);

        ProblemDetail problem = handler.handleValidation(new MethodArgumentNotValidException(parameter, result));

        assertThat(problem.getStatus()).isEqualTo(400);
        assertThat(problem.getDetail()).contains("name").contains("cpf");
    }

    @Test
    void usesGenericDetailWhenNoFieldErrorsExist() throws NoSuchMethodException {
        var parameter = new org.springframework.core.MethodParameter(
                GlobalExceptionHandlerTest.class.getDeclaredMethod("usesGenericDetailWhenNoFieldErrorsExist"), -1);
        var result = new BeanPropertyBindingResult(new Object(), "request");

        ProblemDetail problem = handler.handleValidation(new MethodArgumentNotValidException(parameter, result));

        assertThat(problem.getDetail()).isEqualTo("Requisição inválida.");
    }
}
