package com.cursosdd.hexagonal.application.ports.out;

import com.cursosdd.hexagonal.application.domain.Address;
import com.cursosdd.hexagonal.application.domain.ZipCode;

public interface FindAddressByZipCodePort {

    Address findByZipCode(ZipCode zipCode);
}
