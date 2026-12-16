
// Representa exclusivamente una contraseña ya procesada mediante un algoritmo seguro de hashing

package com.nexusflow.iam.domain.model.valueobject;

import java.util.Objects;

public record PasswordHash(String value) {

    public PasswordHash {
        Objects.requireNonNull(value, "Password hash cannot be null");

        value = value.trim();

        if (value.isBlank()) {
            throw new IllegalArgumentException(
                    "Password hash cannot be empty");
        }
    }
}