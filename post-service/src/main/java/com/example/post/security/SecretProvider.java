package com.example.post.security;

import com.example.post.model.AppConfig;
import com.example.post.repository.AppConfigRepository;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Base64;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class SecretProvider {
    private final AppConfigRepository repo;
    private final AtomicReference<Key> keyRef = new AtomicReference<>();

    public SecretProvider(AppConfigRepository repo) {
        this.repo = repo;
    }

    public Key getSigningKey() {
        Key k = keyRef.get();
        if (k != null) return k;

        Optional<AppConfig> cfg = repo.findById("jwt.secret");
        String secretBase64 = cfg.map(AppConfig::getValue)
                .orElseThrow(() -> new IllegalStateException("JWT secret not available"));
        byte[] bytes = Base64.getDecoder().decode(secretBase64);
        Key newKey = Keys.hmacShaKeyFor(bytes);
        keyRef.compareAndSet(null, newKey);
        return keyRef.get();
    }
}