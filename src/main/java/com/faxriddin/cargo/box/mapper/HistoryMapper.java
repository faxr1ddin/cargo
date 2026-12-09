package com.faxriddin.cargo.box.mapper;

import com.faxriddin.cargo.box.dto.response.HistoryEntryResponse;
import com.faxriddin.cargo.box.entity.BoxStatusHistory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface HistoryMapper {

    @Mapping(source = "box.trackingNumber", target = "truckingNumber")
    @Mapping(source = "changedBy.fullName", target = "changedBy")
    @Mapping(source = "truck.id", target = "truckId")
    HistoryEntryResponse toResponse(BoxStatusHistory entry);
}
