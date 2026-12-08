package com.faxriddin.cargo.user.mapper;

import com.faxriddin.cargo.user.dto.response.UserResponse;
import com.faxriddin.cargo.user.dto.response.UserSummaryResponse;
import com.faxriddin.cargo.user.entity.User;
import com.faxriddin.cargo.warehouse.mapper.WarehouseMapper;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = WarehouseMapper.class)
public interface UserMapper {
    UserSummaryResponse toSummary(User user);

    UserResponse toResponse(User user);
}
