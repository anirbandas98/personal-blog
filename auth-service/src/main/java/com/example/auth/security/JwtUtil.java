package com.example.auth.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;
import com.example.auth.repository.AppConfigRepository;
import com.example.auth.model.AppConfig;

import java.security.Key;
import java.util.Date;
import java.util.Base64;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class JwtUtil {

    private final AppConfigRepository configRepo;
    private final AtomicReference<Key> signingKey = new AtomicReference<>();

    public JwtUtil(AppConfigRepository configRepo) {
        this.configRepo = configRepo;
    }

    private Key getSigningKey() {
        Key key = signingKey.get();
        if (key != null) return key;

        Optional<AppConfig> cfg = configRepo.findById("jwt.secret");
        String secretBase64 = cfg.map(AppConfig::getValue)
                .orElseThrow(() -> new IllegalStateException("JWT secret not initialized"));

        byte[] bytes = Base64.getDecoder().decode(secretBase64);
        Key newKey = Keys.hmacShaKeyFor(bytes);
        signingKey.compareAndSet(null, newKey);
        return signingKey.get();
    }

    public String generateToken(String username) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + 86400000L);

        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public String getUsernameFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}
