
package com.nexusflow.iam.infrastructure.security;

import com.nexusflow.iam.application.port.out.PasswordHasher;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Objects;

public class BCryptPasswordHasher implements PasswordHasher {

    private final BCryptPasswordEncoder passwordEncoder;

    public BCryptPasswordHasher(BCryptPasswordEncoder passwordEncoder) {
        this.passwordEncoder = Objects.requireNonNull(passwordEncoder);
    }

    @Override
    public String hash(String rawPassword) {
        Objects.requireNonNull(rawPassword, "Password cannot be null");

        if (rawPassword.isBlank()) {
            throw new IllegalArgumentException("Password cannot be blank");
        }

        return passwordEncoder.encode(rawPassword);
    }

    @Override
    public boolean matches(String rawPassword, String passwordHash) {
        Objects.requireNonNull(rawPassword, "Password cannot be null");
        Objects.requireNonNull(passwordHash, "Password hash cannot be null");

        return passwordEncoder.matches(rawPassword, passwordHash);
    }
}