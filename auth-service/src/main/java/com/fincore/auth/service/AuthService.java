package com.fincore.auth.service;

import com.fincore.auth.dto.*;
import com.fincore.auth.entity.Role;
import com.fincore.auth.entity.UserCredential;
import com.fincore.auth.exception.AuthException;
import com.fincore.auth.repository.UserCredentialRepository;
import io.jsonwebtoken.Claims;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserCredentialRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final RestTemplate restTemplate;

    public AuthService(UserCredentialRepository repository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       AuthenticationManager authenticationManager,
                       RestTemplate restTemplate) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.restTemplate = restTemplate;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        if (repository.existsByEmail(normalizedEmail)) {
            throw new AuthException("Email is already registered", HttpStatus.CONFLICT);
        }

        Role assignedRole = request.role() != null ? request.role() : Role.CUSTOMER;
        UserCredential user = new UserCredential(
                request.fullName().trim(),
                normalizedEmail,
                passwordEncoder.encode(request.password()),
                assignedRole
        );

        UserCredential saved = repository.save(user);
        syncCustomerProfile(saved, request.phone(), request.address());

        String token = jwtService.generateToken(saved);
        return new AuthResponse(token, saved.getId(), saved.getFullName(), saved.getEmail(), saved.getRole().name());
    }

    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.password())
        );

        UserCredential user = repository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new AuthException("Invalid credentials", HttpStatus.UNAUTHORIZED));

        if (!user.isActive()) {
            throw new AuthException("Account is disabled", HttpStatus.FORBIDDEN);
        }

        String token = jwtService.generateToken(user);
        return new AuthResponse(token, user.getId(), user.getFullName(), user.getEmail(), user.getRole().name());
    }

    public TokenValidationResponse validateToken(String token) {
        if (token == null || token.isBlank() || !jwtService.isTokenValid(token)) {
            return new TokenValidationResponse(false, null, null, null);
        }
        Claims claims = jwtService.extractAllClaims(token);
        Long userId = ((Number) claims.get("userId")).longValue();
        String email = claims.getSubject();
        String role = String.valueOf(claims.get("role"));
        return new TokenValidationResponse(true, userId, email, role);
    }

    public List<UserSummaryDto> getAllUsers() {
        return repository.findAll().stream()
                .map(u -> new UserSummaryDto(
                        u.getId(),
                        u.getFullName(),
                        u.getEmail(),
                        u.getRole().name(),
                        u.isActive(),
                        u.getCreatedAt()
                ))
                .toList();
    }

    private void syncCustomerProfile(UserCredential user, String phone, String address) {
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("userId", user.getId());
            payload.put("fullName", user.getFullName());
            payload.put("email", user.getEmail());
            payload.put("phone", phone != null ? phone : "");
            payload.put("address", address != null ? address : "");
            restTemplate.postForEntity("http://user-service/api/users", payload, Object.class);
        } catch (Exception ex) {
            log.warn("Could not auto-create profile in user-service for userId={}: {}", user.getId(), ex.getMessage());
        }
    }
}