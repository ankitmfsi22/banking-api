package com.mindfire.bankingapi.service;

import com.mindfire.bankingapi.dto.LoginRequest;
import com.mindfire.bankingapi.dto.LoginResponse;
import com.mindfire.bankingapi.exception.InvalidRequestException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(AuthenticationManager authenticationManager, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request) {
        if (request.username() == null || request.username().isBlank()
                || request.password() == null || request.password().isBlank()) {
            throw new InvalidRequestException("Username and password are required");
        }

        try {
            Authentication authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(request.username(), request.password()));

            String token = jwtService.generateToken(authentication);
            log.info("Login successful for user {}", request.username());
            return new LoginResponse(token, "Bearer", jwtService.getExpirationSeconds());
        } catch (AuthenticationException e) {
            log.warn("Login failed for user {}", request.username());
            throw e;
        }
    }
}
