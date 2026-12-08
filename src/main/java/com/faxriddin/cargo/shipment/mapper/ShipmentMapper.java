package com.faxriddin.cargo.shipment.mapper;

import com.faxriddin.cargo.shipment.dto.ShipmentResponse;
import com.faxriddin.cargo.box.entity.Box;
import com.faxriddin.cargo.box.mapper.BoxMapper;
import com.faxriddin.cargo.shipment.entity.Shipment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = BoxMapper.class)
public interface ShipmentMapper {

    @Mapping(source = "shipment.id", target = "id")
    @Mapping(source = "shipment.client.clientCode", target = "clientCode")
    @Mapping(source = "shipment.client.user.fullName", target = "clientName")
    @Mapping(source = "shipment.category", target = "category")
    @Mapping(source = "shipment.comment", target = "comment")
    @Mapping(source = "shipment.boxCount", target = "boxCount")
    @Mapping(source = "boxes", target = "boxes")
    @Mapping(source = "shipment.receivedAt", target = "createdAt")
    ShipmentResponse toResponse(Shipment shipment, List<Box> boxes);
}