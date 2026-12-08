package com.faxriddin.cargo.box.mapper;

import com.faxriddin.cargo.box.dto.response.BoxResponse;
import com.faxriddin.cargo.box.dto.response.MeasurementResponse;
import com.faxriddin.cargo.box.entity.Box;
import com.faxriddin.cargo.box.entity.Measurement;
import com.faxriddin.cargo.warehouse.mapper.WarehouseMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = WarehouseMapper.class)
public interface BoxMapper {

    BoxResponse toResponse(Box box);

    @Mapping(source = "measuredBy.fullName", target = "measuredBy")
    MeasurementResponse toResponse(Measurement measurement);

    List<BoxResponse> toResponseList(List<Box> boxes);
}