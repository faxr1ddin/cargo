package com.faxriddin.cargo.auth.dto;

import com.faxriddin.cargo.user.entity.Role;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresInSeconds,
        UserInfo user
) {
    public record UserInfo(Long id, String username, String fullName, Role role) {
    }
}
