
// Representa el nombre completo de una persona, evitando valores vacíos o inválidos

package com.nexusflow.iam.domain.model.valueobject;

import java.util.Objects;

public record FullName(String value) {

    public FullName {
        Objects.requireNonNull(value, "Full name cannot be null");

        value = value.trim().replaceAll("\\s+", " ");

        if (value.isBlank()) {
            throw new IllegalArgumentException(
                    "Full name cannot be empty");
        }

        if (value.length() < 3 || value.length() > 120) {
            throw new IllegalArgumentException(
                    "Full name must contain between 3 and 120 characters");
        }
    }
}