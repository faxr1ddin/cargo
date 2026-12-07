package com.faxriddin.cargo.warehouse.service;

import com.faxriddin.cargo.common.exceptions.ForbiddenException;
import com.faxriddin.cargo.security.user.AppUserDetails;
import com.faxriddin.cargo.user.entity.Role;
import com.faxriddin.cargo.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WarehouseAccessService {

    private final UserRepository userRepository;

    public void requireAccess(AppUserDetails userDetails, Long warehouseId) {
        if (userDetails.getRole() == Role.SUPER_ADMIN) {
            return;
        }
        if (userDetails.getRole() == Role.MANAGER && userRepository.isManagerOfWarehouse(userDetails.getId(), warehouseId)) {
            return;
        }
        throw new ForbiddenException("You do not have access to this warehouse");
    }
}
