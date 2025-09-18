package com.example.auth.security;

import com.example.auth.model.AppConfig;
import com.example.auth.repository.AppConfigRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.security.SecureRandom;
import java.util.Base64;

@Component
public class JwtSecretInitializer {

    private final AppConfigRepository repo;
    private final String configuredSecret;

    public JwtSecretInitializer(AppConfigRepository repo, @Value("${jwt.secret:}") String configuredSecret) {
        this.repo = repo;
        this.configuredSecret = configuredSecret == null ? "" : configuredSecret.trim();
    }

    @PostConstruct
    public void init() {
        if (!configuredSecret.isEmpty()) {
            repo.findById("jwt.secret")
                .orElseGet(() -> repo.save(new AppConfig("jwt.secret", configuredSecret)));
            return;
        }

        repo.findById("jwt.secret").orElseGet(() -> {
            try {
                byte[] key = new byte[32];
                SecureRandom.getInstanceStrong().nextBytes(key);
                String b64 = Base64.getEncoder().encodeToString(key);
                return repo.save(new AppConfig("jwt.secret", b64));
            } catch (Exception e) {
                throw new RuntimeException("Failed to generate jwt secret", e);
            }
        });
    }
}