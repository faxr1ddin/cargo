package com.faxriddin.cargo.security;

import com.faxriddin.cargo.common.exceptions.NotFoundException;
import com.faxriddin.cargo.security.user.AppUserDetails;
import com.faxriddin.cargo.user.entity.Role;

public final class ClientDataScope {

    private ClientDataScope() {
    }

    public static void requireOwnData(AppUserDetails actor, Long ownerUserId, String entity, Object id) {
        if (actor.getRole() == Role.CLIENT && !actor.getId().equals(ownerUserId)) {
            throw new NotFoundException(entity, id);
        }
    }
}
