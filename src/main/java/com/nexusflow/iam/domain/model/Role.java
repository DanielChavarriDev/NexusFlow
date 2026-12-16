
package com.nexusflow.iam.domain.model;

import com.nexusflow.iam.domain.model.enums.RoleScope;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public class Role {

    private final UUID id;
    private final String name;
    private final String description;
    private final RoleScope scope;
    private final UUID companyId;
    private final Set<UUID> permissionIds;

    private Role(
            UUID id,
            String name,
            String description,
            RoleScope scope,
            UUID companyId,
            Set<UUID> permissionIds) {

        this.id = Objects.requireNonNull(id, "Role ID cannot be null");
        this.name = validateName(name);
        this.description = validateDescription(description);
        this.scope = Objects.requireNonNull(scope, "Role scope cannot be null");
        this.companyId = validateCompanyOwnership(scope, companyId);
        this.permissionIds = new HashSet<>(
                Objects.requireNonNull(permissionIds, "Permission IDs cannot be null"));
    }

    public static Role createPlatformRole(
            String name,
            String description) {

        return new Role(
                UUID.randomUUID(),
                name,
                description,
                RoleScope.PLATFORM,
                null,
                Set.of());
    }

    public static Role createCompanyRole(
            String name,
            String description,
            UUID companyId) {

        return new Role(
                UUID.randomUUID(),
                name,
                description,
                RoleScope.COMPANY,
                companyId,
                Set.of());
    }

    public void assignPermission(UUID permissionId) {

        Objects.requireNonNull(permissionId, "Permission ID cannot be null");

        if (!permissionIds.add(permissionId)) {
            throw new IllegalStateException(
                    "Permission is already assigned");
        }
    }

    public void removePermission(UUID permissionId) {

        Objects.requireNonNull(permissionId, "Permission ID cannot be null");

        if (!permissionIds.remove(permissionId)) {
            throw new IllegalStateException(
                    "Permission is not assigned");
        }
    }

    private String validateName(String name) {

        Objects.requireNonNull(name, "Role name cannot be null");

        String normalized = name.trim().toUpperCase();

        if (!normalized.matches("[A-Z][A-Z0-9_]{2,49}")) {
            throw new IllegalArgumentException("Invalid role name");
        }

        return normalized;
    }

    private String validateDescription(String description) {

        Objects.requireNonNull(description, "Role description cannot be null");

        String normalized = description.trim();

        if (normalized.isBlank() || normalized.length() > 200) {
            throw new IllegalArgumentException(
                    "Invalid role description");
        }

        return normalized;
    }

    private UUID validateCompanyOwnership(
            RoleScope scope,
            UUID companyId) {

        if (scope == RoleScope.PLATFORM && companyId != null) {
            throw new IllegalArgumentException(
                    "Platform roles cannot belong to a company");
        }

        if (scope == RoleScope.COMPANY && companyId == null) {
            throw new IllegalArgumentException(
                    "Company roles must belong to a company");
        }

        return companyId;
    }

    public static Role reconstitute(
            UUID id,
            String name,
            String description,
            RoleScope scope,
            UUID companyId,
            Set<UUID> permissionIds) {

        return new Role(
                id,
                name,
                description,
                scope,
                companyId,
                permissionIds);
    }

    public boolean isPlatformRole() {
        return scope == RoleScope.PLATFORM;
    }

    public boolean isCompanyRole() {
        return scope == RoleScope.COMPANY;
    }

    public boolean belongsToCompany(UUID companyId) {

        return this.companyId != null
                && this.companyId.equals(companyId);
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public RoleScope getScope() {
        return scope;
    }

    public UUID getCompanyId() {
        return companyId;
    }

    public Set<UUID> getPermissionIds() {
        return Set.copyOf(permissionIds);
    }
}