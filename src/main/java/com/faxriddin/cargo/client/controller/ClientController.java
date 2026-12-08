package com.faxriddin.cargo.client.controller;

import com.faxriddin.cargo.client.dto.response.ClientRegistrationResponse;
import com.faxriddin.cargo.client.dto.response.ClientResponse;
import com.faxriddin.cargo.client.dto.request.RegisterClientRequest;
import com.faxriddin.cargo.client.service.ClientService;
import com.faxriddin.cargo.common.helpers.PageResponse;
import com.faxriddin.cargo.security.annotations.ClientOnly;
import com.faxriddin.cargo.security.annotations.ManagerOrAdmin;
import com.faxriddin.cargo.security.annotations.StaffOnly;
import com.faxriddin.cargo.security.user.AppUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
@Tag(name = "Clients")
public class ClientController {

    private final ClientService clientService;

    @Operation(summary = "Add new client")
    @ManagerOrAdmin
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public ClientRegistrationResponse create(@Valid @RequestBody RegisterClientRequest request, @Parameter(hidden = true) @AuthenticationPrincipal AppUserDetails appUserDetails) {
        return clientService.register(request, appUserDetails);
    }

    @Operation(summary = "List of clients")
    @StaffOnly
    @GetMapping
    public PageResponse<ClientResponse> list(@ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return clientService.list(pageable);
    }

    @Operation(summary = "Get client details by code")
    @StaffOnly
    @GetMapping("/by-code/{code}")
    public ClientResponse getByCode(@PathVariable @Pattern(regexp = "^[Cc]-[0-9]{1,10}$", message = "Invalid client code") String code) {
        return clientService.getByCode(code);
    }

    @Operation(summary = "Get Me")
    @ClientOnly
    @GetMapping("/me")
    public ClientResponse getMe(@Parameter(hidden = true) @AuthenticationPrincipal AppUserDetails appUserDetails) {
        return clientService.getOwn(appUserDetails);
    }

    @Operation(summary = "Get client details by ID")
    @GetMapping("/{id}")
    public ClientResponse getById(@PathVariable Long id, @Parameter(hidden = true) @AuthenticationPrincipal AppUserDetails appUserDetails) {
        return clientService.getById(id, appUserDetails);
    }
}

