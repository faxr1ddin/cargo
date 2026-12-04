package com.faxriddin.cargo.country.repository;

import com.faxriddin.cargo.country.entity.Country;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CountryRepository extends JpaRepository<Country, Long> {
    boolean existsByNameIgnoreCase(String name);

    boolean existsByIsoCode(String isoCode);
}