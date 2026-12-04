package com.faxriddin.cargo.country.mapper;

import com.faxriddin.cargo.country.dto.CountryResponse;
import com.faxriddin.cargo.country.entity.Country;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CountryMapper {
    CountryResponse toResponse(Country country);
}
