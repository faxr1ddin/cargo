package com.faxriddin.cargo.auth.service;

import com.faxriddin.cargo.auth.dto.LoginRequest;
import com.faxriddin.cargo.auth.dto.LoginResponse;
import com.faxriddin.cargo.common.exceptions.NotFoundException;
import com.faxriddin.cargo.security.jwt.JwtService;
import com.faxriddin.cargo.user.entity.User;
import com.faxriddin.cargo.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;

    public LoginResponse login(LoginRequest request) {
        String username = request.username().trim().toLowerCase(Locale.ROOT);

        authenticationManager.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(username, request.password()));

        User user = userRepository.findByUsername(username).orElseThrow(() -> new NotFoundException("User ", username));

        return new LoginResponse(jwtService.generate(request.username()), "Bearer", jwtService.getTtl().getSeconds(), toInfo(user));
    }

    private LoginResponse.UserInfo toInfo(User user) {
        return new LoginResponse.UserInfo(user.getId(), user.getUsername(), user.getFullName(), user.getRole());
    }
}
