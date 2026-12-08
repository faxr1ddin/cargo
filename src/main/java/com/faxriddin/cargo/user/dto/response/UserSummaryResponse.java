package com.faxriddin.cargo.user.dto.response;

import com.faxriddin.cargo.user.entity.Role;

public record UserSummaryResponse(Long id, String username, String fullName, Role role, boolean blocked) {
}
