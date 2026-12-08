package com.faxriddin.cargo.user.service;

import com.faxriddin.cargo.common.error.ErrorCode;
import com.faxriddin.cargo.common.exceptions.BusinessException;
import com.faxriddin.cargo.common.exceptions.NotFoundException;
import com.faxriddin.cargo.common.helpers.PageResponse;
import com.faxriddin.cargo.common.helpers.SortWhitelist;
import com.faxriddin.cargo.user.dto.request.CreateUserRequest;
import com.faxriddin.cargo.user.dto.response.UserResponse;
import com.faxriddin.cargo.user.dto.response.UserSummaryResponse;
import com.faxriddin.cargo.user.entity.Role;
import com.faxriddin.cargo.user.entity.User;
import com.faxriddin.cargo.user.mapper.UserMapper;
import com.faxriddin.cargo.user.repository.UserRepository;
import com.faxriddin.cargo.warehouse.entity.Warehouse;
import com.faxriddin.cargo.warehouse.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private static final Set<Role> CREATABLE_ROlES = EnumSet.of(Role.MANAGER, Role.CASHIER);
    private static final Set<String> SORTABLE_FIELDS = Set.of("id", "username", "fullName", "role", "blocked", "createdAt");
    private final UserRepository userRepository;
    private final WarehouseRepository warehouseRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Transactional
    public UserResponse createStaff(CreateUserRequest request) {
        if (!CREATABLE_ROlES.contains(request.role())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Only MANAGER and CASHIER accounts can be created here");
        }
        if (userRepository.existsByUsername(request.username())) {
            throw new BusinessException(ErrorCode.CONFLICT, "Username already exists: " + request.username());
        }
        User user = new User();
        user.setUsername(request.username());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName().trim());
        user.setRole(request.role());

        if (request.role() == Role.MANAGER) {
            user.getWarehouses().addAll(loadActiveWarehouses(request.warehouseIds()));
        } else if (request.warehouseIds() != null && !request.warehouseIds().isEmpty()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Warehouses can only be assigned to managers");
        }

        User saved = userRepository.save(user);
        log.info("Staff user created: id={}, role={}", saved.getId(), saved.getRole());
        return userMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<UserSummaryResponse> list(Role role, Pageable pageable) {
        SortWhitelist.check(pageable, SORTABLE_FIELDS);
        Page<User> page = (role == null) ? userRepository.findAll(pageable) : userRepository.findByRole(role, pageable);
        return PageResponse.from(page.map(userMapper::toSummary));
    }

    @Transactional(readOnly = true)
    public UserResponse getById(Long id) {
        return userMapper.toResponse(findOrThrow(id));
    }

    @Transactional
    public UserResponse assignWarehouses(Long userId, Set<Long> warehouseIds) {
        User user = findOrThrow(userId);
        if (user.getRole() != Role.MANAGER) {
            throw new BusinessException("Only managers can be assigned to warehouses");
        }
        Set<Warehouse> warehouses = loadActiveWarehouses(warehouseIds);
        user.getWarehouses().clear();
        user.getWarehouses().addAll(warehouses);
        log.info("Warehouses of manager {} change to {}", userId, warehouseIds);
        return userMapper.toResponse(user);
    }

    @Transactional
    public UserResponse setBlocked(Long targetId, boolean blocked, Long currentUserId) {
        User user = findOrThrow(targetId);
        if (blocked && user.getId().equals(currentUserId)) {
            throw new BusinessException("You can not block yourself");
        }
        user.setBlocked(blocked);
        log.info("User {} {} by user {}", targetId, blocked ? "blocked" : "unblocked", currentUserId);
        return userMapper.toResponse(user);
    }

    private User findOrThrow(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new NotFoundException("User ", id));
    }

    private Set<Warehouse> loadActiveWarehouses(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "A manager must be assigned at least one warehouse");
        }
        List<Warehouse> found = warehouseRepository.findAllById(ids);

        Set<Long> missing = new TreeSet<>(ids);
        found.forEach(w -> missing.remove(w.getId()));
        if (!missing.isEmpty()) {
            throw new NotFoundException("Warehouse", missing);
        }

        List<String> inactive = found.stream().filter(w -> !w.isActive()).map(Warehouse::getName).toList();
        if (!inactive.isEmpty()) {
            throw new BusinessException("Inactive warehouses cannot be assigned: " + inactive);
        }
        return new LinkedHashSet<>(found);
    }
}
