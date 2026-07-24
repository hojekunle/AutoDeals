package com.autodeals.infrastructure.security;

import com.autodeals.domain.enums.Role;
import com.autodeals.infrastructure.properties.AutodealsProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private final AutodealsProperties properties;
    private final SecretKey key;

    public JwtService(AutodealsProperties properties) {
        this.properties = properties;
        this.key = Keys.hmacShaKeyFor(properties.getJwt().getSecret().getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(UUID userId, String email, Set<Role> roles) {
        return buildToken(userId, email, roles, properties.getJwt().getExpirationMs(), "access");
    }

    public String generateRefreshToken(UUID userId, String email, Set<Role> roles) {
        return buildToken(userId, email, roles, properties.getJwt().getRefreshExpirationMs(), "refresh");
    }

    private String buildToken(UUID userId, String email, Set<Role> roles, long expirationMs, String type) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);
        List<String> roleNames = roles.stream().map(Enum::name).collect(Collectors.toList());
        return Jwts.builder()
                .subject(userId.toString())
                .claim("email", email)
                .claim("roles", roleNames)
                .claim("type", type)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(key)
                .compact();
    }

    public Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public UUID getUserId(String token) {
        return UUID.fromString(parseClaims(token).getSubject());
    }

    public String getEmail(String token) {
        return parseClaims(token).get("email", String.class);
    }

    @SuppressWarnings("unchecked")
    public Collection<String> getRoles(String token) {
        return parseClaims(token).get("roles", Collection.class);
    }

    public boolean isAccessToken(String token) {
        return "access".equals(parseClaims(token).get("type", String.class));
    }

    public boolean isRefreshToken(String token) {
        return "refresh".equals(parseClaims(token).get("type", String.class));
    }

    public long getExpirationMs() {
        return properties.getJwt().getExpirationMs();
    }
}
