package com.faxriddin.cargo.warehouse.mapper;

import com.faxriddin.cargo.warehouse.dto.WarehouseShortResponse;
import com.faxriddin.cargo.warehouse.entity.Warehouse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface WarehouseMapper {
    WarehouseShortResponse toShort(Warehouse warehouse);
}
