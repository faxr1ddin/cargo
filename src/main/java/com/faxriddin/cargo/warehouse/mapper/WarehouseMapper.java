package com.faxriddin.cargo.warehouse.mapper;

import com.faxriddin.cargo.country.mapper.CountryMapper;
import com.faxriddin.cargo.warehouse.dto.response.WarehouseResponse;
import com.faxriddin.cargo.warehouse.dto.response.WarehouseShortResponse;
import com.faxriddin.cargo.warehouse.entity.Warehouse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = CountryMapper.class)
public interface WarehouseMapper {
    WarehouseShortResponse toShort(Warehouse warehouse);

    WarehouseResponse toResponse(Warehouse warehouse);
}
