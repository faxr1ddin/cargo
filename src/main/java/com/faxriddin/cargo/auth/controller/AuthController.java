package com.faxriddin.cargo.auth.controller;

import com.faxriddin.cargo.auth.dto.LoginRequest;
import com.faxriddin.cargo.auth.dto.LoginResponse;
import com.faxriddin.cargo.auth.service.AuthService;
import com.faxriddin.cargo.security.user.AppUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Login and current user")
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "login", description = "Returns a JWT. Paste it into a Authorize button")
    @SecurityRequirements
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @Operation(summary = "Current user")
    @GetMapping("/me")
    public LoginResponse.UserInfo me(@Parameter(hidden = true) @AuthenticationPrincipal AppUserDetails principal) {
        return new LoginResponse.UserInfo(principal.getId(), principal.getUsername(), null, principal.getRole());
    }
}
