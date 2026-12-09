package com.mindfire.bankingapi.service;

import com.mindfire.bankingapi.config.JwtConfig;
import com.mindfire.bankingapi.config.JwtProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTest {

    private JwtService jwtService;
    private JwtDecoder jwtDecoder;

    @BeforeEach
    void setUp() {
        JwtProperties jwtProperties = new JwtProperties("test-secret-key-for-banking-api-unit-tests", "banking-api", 60);
        JwtConfig jwtConfig = new JwtConfig(jwtProperties);
        jwtService = new JwtService(jwtConfig.jwtEncoder(), jwtProperties);
        jwtDecoder = jwtConfig.jwtDecoder();
    }

    @Test
    void generateToken_containsUsernameRolesAndIssuer() {
        Authentication authentication = UsernamePasswordAuthenticationToken.authenticated(
                "admin", null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN"), new SimpleGrantedAuthority("ROLE_USER")));

        String token = jwtService.generateToken(authentication);
        Jwt jwt = jwtDecoder.decode(token);

        assertEquals("admin", jwt.getSubject());
        assertEquals("banking-api", jwt.getClaimAsString("iss"));
        assertEquals(List.of("ADMIN", "USER"), jwt.getClaimAsStringList("roles"));
    }

    @Test
    void decode_rejectsTamperedToken() {
        Authentication authentication = UsernamePasswordAuthenticationToken.authenticated(
                "user", null, List.of(new SimpleGrantedAuthority("ROLE_USER")));
        String token = jwtService.generateToken(authentication);
        String tamperedToken = token.substring(0, token.length() - 2) + "xx";

        assertThrows(JwtException.class, () -> jwtDecoder.decode(tamperedToken));
    }

    @Test
    void jwtConfig_rejectsShortSecret() {
        JwtProperties shortSecret = new JwtProperties("too-short", "banking-api", 60);

        assertThrows(IllegalStateException.class, () -> new JwtConfig(shortSecret));
    }
}
