package com.faxriddin.cargo.tariff.mapper;

import com.faxriddin.cargo.tariff.dto.TariffResponse;
import com.faxriddin.cargo.tariff.entity.Tariff;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TariffMapper {

    @Mapping(source = "route.id", target = "routeId")
    TariffResponse toResponse(Tariff tariff);
}
