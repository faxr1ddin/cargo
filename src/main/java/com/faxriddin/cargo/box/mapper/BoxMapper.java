package com.faxriddin.cargo.box.mapper;

import com.faxriddin.cargo.box.dto.BoxResponse;
import com.faxriddin.cargo.box.entity.Box;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface BoxMapper {
    BoxResponse toResponse(Box box);
    List<BoxResponse> toResponseList(List<Box> boxes);
}
