package com.faxriddin.cargo.user.controller;

import com.faxriddin.cargo.common.helpers.PageResponse;
import com.faxriddin.cargo.security.user.AppUserDetails;
import com.faxriddin.cargo.user.dto.CreateUserRequest;
import com.faxriddin.cargo.user.dto.UserResponse;
import com.faxriddin.cargo.user.dto.UserSummaryResponse;
import com.faxriddin.cargo.user.entity.Role;
import com.faxriddin.cargo.user.service.UserService;
import com.faxriddin.cargo.warehouse.dto.AssignWarehousesRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPER_ADMIN')")
@Tag(name = "Users", description = "User management (SUPER_ADMIN only)")
public class UserController {

    private final UserService userService;

    @Operation(summary = "Create a manager or cashier")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody CreateUserRequest request) {
        return userService.createStaff(request);
    }

    @Operation(summary = "List users", description = "Paged, optional filter by role")
    @GetMapping
    public PageResponse<UserSummaryResponse> list(@RequestParam(required = false) Role role, @Parameter(hidden = true) @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return userService.list(role, pageable);
    }

    @Operation(summary = "Users details with assigned warehouses")
    @GetMapping("/{id}")
    public UserResponse get(@PathVariable Long id) {
        return userService.getById(id);
    }

    @Operation(summary = "Replace a warehouses of manager")
    @PutMapping("/{id}/warehouses")
    public UserResponse assignWarehouses(@PathVariable Long id, @Valid @RequestBody AssignWarehousesRequest request) {
        return userService.assignWarehouses(id, request.warehouseIds());
    }

    @Operation(summary = "Block a user", description = "A blocked user can not log in and existing tokens stop working")
    @PostMapping("/{id}/block")
    public UserResponse block(@PathVariable Long id, @Parameter(hidden = true) @AuthenticationPrincipal AppUserDetails principal) {
        return userService.setBlocked(id, true, principal.getId());
    }

    @Operation(summary = "Unblock a user")
    @PostMapping("/{id}/unblock")
    public UserResponse unblock(@PathVariable Long id, @Parameter(hidden = true) @AuthenticationPrincipal AppUserDetails principal) {
        return userService.setBlocked(id, false, principal.getId());
    }
}
