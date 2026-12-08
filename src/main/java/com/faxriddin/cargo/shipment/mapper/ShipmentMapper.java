package com.faxriddin.cargo.shipment.mapper;

import com.faxriddin.cargo.client.mapper.ClientMapper;
import com.faxriddin.cargo.route.mapper.RouteMapper;
import com.faxriddin.cargo.shipment.dto.ShipmentResponse;
import com.faxriddin.cargo.box.entity.Box;
import com.faxriddin.cargo.box.mapper.BoxMapper;
import com.faxriddin.cargo.shipment.entity.Shipment;
import com.faxriddin.cargo.shipment.entity.ShipmentStatus;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring",
        uses = {BoxMapper.class, ClientMapper.class, RouteMapper.class},
        imports = {ShipmentStatus.class, Box.class})
public interface ShipmentMapper {

    @Mapping(source = "shipment.id", target = "id")
    @Mapping(source = "shipment.client", target = "client")
    @Mapping(source = "shipment.route", target = "route")
    @Mapping(source = "shipment.category", target = "category")
    @Mapping(source = "shipment.comment", target = "comment")
    @Mapping(source = "shipment.boxCount", target = "boxCount")
    @Mapping(target = "status", expression = "java(ShipmentStatus.of(boxes.stream().map(Box::getStatus).toList()))")
    @Mapping(source = "shipment.receivedBy.fullName", target = "receivedBy")
    @Mapping(source = "shipment.receivedAt", target = "receivedAt")
    @Mapping(source = "boxes", target = "boxes")
    ShipmentResponse toResponse(Shipment shipment, List<Box> boxes);
}