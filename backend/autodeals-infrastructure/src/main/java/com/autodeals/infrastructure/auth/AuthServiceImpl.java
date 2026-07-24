package com.autodeals.infrastructure.auth;

import com.autodeals.application.dto.AuthResponse;
import com.autodeals.application.dto.LoginRequest;
import com.autodeals.application.dto.RegisterRequest;
import com.autodeals.application.exception.DomainException;
import com.autodeals.application.exception.UnauthorizedException;
import com.autodeals.application.port.UserRepository;
import com.autodeals.application.service.AuthService;
import com.autodeals.domain.entity.User;
import com.autodeals.domain.enums.Role;
import com.autodeals.infrastructure.security.JwtService;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail().toLowerCase())) {
            throw new DomainException("Email already registered");
        }
        Role role = request.getRole() != null ? request.getRole() : Role.BUYER;
        if (role == Role.ADMIN) {
            throw new DomainException("Cannot self-register as ADMIN");
        }

        User user = new User(
                request.getEmail().toLowerCase(),
                passwordEncoder.encode(request.getPassword()),
                request.getFirstName(),
                request.getLastName(),
                Set.of(role)
        );
        user.setPhone(request.getPhone());
        user.setCompanyName(request.getCompanyName());
        User saved = userRepository.save(user);
        return toAuthResponse(saved);
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail().toLowerCase())
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));
        if (user.isBanned() || !user.isEnabled()) {
            throw new UnauthorizedException("Account is disabled or banned");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid credentials");
        }
        user.setLastLoginAt(Instant.now());
        userRepository.save(user);
        return toAuthResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse refresh(String refreshToken) {
        if (!jwtService.isRefreshToken(refreshToken)) {
            throw new UnauthorizedException("Invalid refresh token");
        }
        UUID userId = jwtService.getUserId(refreshToken);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UnauthorizedException("User not found"));
        if (user.isBanned() || !user.isEnabled()) {
            throw new UnauthorizedException("Account is disabled or banned");
        }
        return toAuthResponse(user);
    }

    @Override
    public void logout(UUID userId) {
        // Stateless JWT — client discards tokens. Hook for denylist if needed.
    }

    private AuthResponse toAuthResponse(User user) {
        String access = jwtService.generateAccessToken(user.getId(), user.getEmail(), user.getRoles());
        String refresh = jwtService.generateRefreshToken(user.getId(), user.getEmail(), user.getRoles());
        return new AuthResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRoles(),
                access,
                refresh,
                jwtService.getExpirationMs() / 1000
        );
    }
}
