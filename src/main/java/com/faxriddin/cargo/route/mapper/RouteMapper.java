package com.faxriddin.cargo.route.mapper;

import com.faxriddin.cargo.route.dto.response.RouteResponse;
import com.faxriddin.cargo.route.dto.response.RouteShortResponse;
import com.faxriddin.cargo.route.entity.Route;
import com.faxriddin.cargo.warehouse.mapper.WarehouseMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = WarehouseMapper.class)
public interface RouteMapper {

    @Mapping(target = "activeTariff", ignore = true)
    RouteResponse toResponse(Route route);

    RouteShortResponse toShort(Route route);
}