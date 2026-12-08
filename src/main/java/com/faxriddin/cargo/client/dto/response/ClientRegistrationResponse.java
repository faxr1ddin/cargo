package com.faxriddin.cargo.client.dto.response;

public record ClientRegistrationResponse(ClientResponse client, String username, String temporaryPassword) {
}
