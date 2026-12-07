package com.faxriddin.cargo.client.dto;

public record ClientRegistrationResponse(ClientResponse client, String username, String temporaryPassword) {
}
