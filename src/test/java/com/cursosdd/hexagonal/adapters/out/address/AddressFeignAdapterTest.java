package com.cursosdd.hexagonal.adapters.out.address;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.cursosdd.hexagonal.adapters.out.address.dto.AddressApiResponse;
import com.cursosdd.hexagonal.application.domain.Address;
import com.cursosdd.hexagonal.application.domain.ZipCode;
import com.cursosdd.hexagonal.application.domain.exception.AddressNotFoundException;
import com.cursosdd.hexagonal.application.domain.exception.AddressServiceUnavailableException;
import feign.FeignException;
import feign.Request;
import feign.RetryableException;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import org.junit.jupiter.api.Test;

class AddressFeignAdapterTest {

    private final AddressFeignClient client = mock(AddressFeignClient.class);
    private final AddressFeignAdapter adapter = new AddressFeignAdapter(client);
    private final ZipCode zipCode = new ZipCode("38400000");
    private final Request request =
            Request.create(Request.HttpMethod.GET, "/addresses/38400000", Collections.emptyMap(), null,
                    StandardCharsets.UTF_8, null);

    @Test
    void mapsSuccessfulResponse() {
        when(client.findByZipCode("38400000")).thenReturn(new AddressApiResponse("Rua Cacoal", "Uberlândia", "MG"));

        Address address = adapter.findByZipCode(zipCode);

        assertThat(address.street()).isEqualTo("Rua Cacoal");
        assertThat(address.neighborhood()).isEmpty();
        assertThat(address.city()).isEqualTo("Uberlândia");
        assertThat(address.zipCode()).isEqualTo(zipCode);
    }

    @Test
    void fillsMissingStreetWithEmptyText() {
        when(client.findByZipCode("38400000")).thenReturn(new AddressApiResponse(null, "Uberlândia", "MG"));

        assertThat(adapter.findByZipCode(zipCode).street()).isEmpty();
    }

    @Test
    void translatesNotFoundToAddressNotFound() {
        when(client.findByZipCode("38400000")).thenThrow(new FeignException.NotFound("nf", request, null, null));

        assertThatThrownBy(() -> adapter.findByZipCode(zipCode)).isInstanceOf(AddressNotFoundException.class);
    }

    @Test
    void translatesServerErrorToServiceUnavailable() {
        when(client.findByZipCode("38400000"))
                .thenThrow(new FeignException.InternalServerError("boom", request, null, null));

        assertThatThrownBy(() -> adapter.findByZipCode(zipCode))
                .isInstanceOf(AddressServiceUnavailableException.class);
    }

    @Test
    void translatesConnectionFailureToServiceUnavailable() {
        when(client.findByZipCode("38400000")).thenThrow(new RetryableException(-1, "timeout",
                Request.HttpMethod.GET, new SocketTimeoutException(), (Long) null, request));

        assertThatThrownBy(() -> adapter.findByZipCode(zipCode))
                .isInstanceOf(AddressServiceUnavailableException.class);
    }

    @Test
    void rejectsBlankCityOrStateAsNotFound() {
        when(client.findByZipCode("38400000")).thenReturn(new AddressApiResponse("Rua", "", "MG"));

        assertThatThrownBy(() -> adapter.findByZipCode(zipCode)).isInstanceOf(AddressNotFoundException.class);
    }

    @Test
    void rejectsEmptyResponseAsNotFound() {
        when(client.findByZipCode("38400000")).thenReturn(null);

        assertThatThrownBy(() -> adapter.findByZipCode(zipCode)).isInstanceOf(AddressNotFoundException.class);
    }
}
