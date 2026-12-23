package com.cursosdd.hexagonal.adapters.out.address;

import com.cursosdd.hexagonal.adapters.out.address.dto.AddressApiResponse;
import com.cursosdd.hexagonal.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "address-api", url = "${address-api.url}", configuration = FeignConfig.class)
public interface AddressFeignClient {

    @GetMapping("/addresses/{zip_code}")
    AddressApiResponse findByZipCode(@PathVariable("zip_code") String zipCode);
}
