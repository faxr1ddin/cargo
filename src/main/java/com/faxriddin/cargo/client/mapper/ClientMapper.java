package com.faxriddin.cargo.client.mapper;

import com.faxriddin.cargo.client.dto.response.ClientResponse;
import com.faxriddin.cargo.client.dto.response.ClientShortResponse;
import com.faxriddin.cargo.client.entity.Client;
import com.faxriddin.cargo.route.mapper.RouteMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = RouteMapper.class)
public interface ClientMapper {
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.fullName", target = "fullName")
    @Mapping(source = "user.blocked", target = "blocked")
    ClientResponse toResponse(Client client);

    @Mapping(source = "user.fullName", target = "fullName")
    ClientShortResponse toShort(Client client);
}
