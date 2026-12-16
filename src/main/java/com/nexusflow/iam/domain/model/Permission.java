
package com.nexusflow.iam.domain.model;

import java.util.Objects;
import java.util.UUID;

public class Permission {

    private final UUID id;
    private final String code;
    private final String description;

    private Permission(
            UUID id,
            String code,
            String description) {
        this.id = Objects.requireNonNull(id);
        this.code = validateCode(code);
        this.description = validateDescription(description);
    }

    public static Permission create(
            String code,
            String description) {
        return new Permission(
                UUID.randomUUID(),
                code,
                description);
    }

    private String validateCode(String code) {
        Objects.requireNonNull(code, "Permission code cannot be null");

        String normalized = code.trim().toUpperCase();

        if (!normalized.matches("[A-Z][A-Z0-9_]*\\.[A-Z][A-Z0-9_]*")) {
            throw new IllegalArgumentException(
                    "Permission code must follow RESOURCE.ACTION format");
        }

        return normalized;
    }

    private String validateDescription(String description) {
        Objects.requireNonNull(description);

        String normalized = description.trim();

        if (normalized.isBlank() || normalized.length() > 200) {
            throw new IllegalArgumentException(
                    "Invalid permission description");
        }

        return normalized;
    }

    public static Permission reconstitute(
            UUID id,
            String code,
            String description) {
        return new Permission(
                id,
                code,
                description);
    }

    public UUID getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }
}