package com.cursosdd.hexagonal.adapters.out.address;

import com.cursosdd.hexagonal.adapters.out.address.dto.AddressApiResponse;
import com.cursosdd.hexagonal.application.domain.Address;
import com.cursosdd.hexagonal.application.domain.ZipCode;
import com.cursosdd.hexagonal.application.domain.exception.AddressNotFoundException;
import com.cursosdd.hexagonal.application.domain.exception.AddressServiceUnavailableException;
import com.cursosdd.hexagonal.application.ports.out.FindAddressByZipCodePort;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class AddressFeignAdapter implements FindAddressByZipCodePort {

    private static final Logger LOGGER = LoggerFactory.getLogger(AddressFeignAdapter.class);

    private final AddressFeignClient client;

    public AddressFeignAdapter(AddressFeignClient client) {
        this.client = client;
    }

    @Override
    public Address findByZipCode(ZipCode zipCode) {
        AddressApiResponse response = fetch(zipCode);
        if (response == null) {
            throw new AddressNotFoundException();
        }
        return new Address(zipCode, response.street(), "", response.city(), response.state());
    }

    private AddressApiResponse fetch(ZipCode zipCode) {
        try {
            return client.findByZipCode(zipCode.value());
        } catch (FeignException.NotFound exception) {
            LOGGER.info("Address service has no address for zip code {}", zipCode.value());
            throw new AddressNotFoundException();
        } catch (FeignException exception) {
            LOGGER.warn("Address service failed with status {}", exception.status());
            throw new AddressServiceUnavailableException(exception);
        }
    }
}
