
package com.nexusflow.iam.domain.model;

import com.nexusflow.iam.domain.model.enums.MembershipStatus;

import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public class Membership {

    private final UUID id;
    private final UUID userId;
    private final UUID companyId;
    private final Set<UUID> roleIds;
    private MembershipStatus status;
    private final Instant createdAt;

    private Membership(
            UUID id,
            UUID userId,
            UUID companyId,
            Set<UUID> roleIds,
            MembershipStatus status,
            Instant createdAt) {
        this.id = Objects.requireNonNull(id);
        this.userId = Objects.requireNonNull(userId);
        this.companyId = Objects.requireNonNull(companyId);
        this.roleIds = new HashSet<>(roleIds);
        this.status = Objects.requireNonNull(status);
        this.createdAt = Objects.requireNonNull(createdAt);
    }

    public static Membership create(
            UUID userId,
            UUID companyId) {
        return new Membership(
                UUID.randomUUID(),
                userId,
                companyId,
                Set.of(),
                MembershipStatus.PENDING,
                Instant.now());
    }

    public void activate() {
        if (status != MembershipStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending memberships can be activated");
        }

        this.status = MembershipStatus.ACTIVE;
    }

    public void deactivate() {
        if (status == MembershipStatus.INACTIVE) {
            throw new IllegalStateException(
                    "Membership is already inactive");
        }

        this.status = MembershipStatus.INACTIVE;
    }

    public void assignRole(UUID roleId) {
        Objects.requireNonNull(roleId);

        if (status != MembershipStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Roles can only be assigned to active memberships");
        }

        if (!roleIds.add(roleId)) {
            throw new IllegalStateException(
                    "Role is already assigned");
        }
    }

    public void removeRole(UUID roleId) {
        if (!roleIds.remove(roleId)) {
            throw new IllegalStateException(
                    "Role is not assigned to this membership");
        }
    }

    public static Membership reconstitute(
            UUID id,
            UUID userId,
            UUID companyId,
            Set<UUID> roleIds,
            MembershipStatus status,
            Instant createdAt) {
        return new Membership(
                id,
                userId,
                companyId,
                roleIds,
                status,
                createdAt);
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getCompanyId() {
        return companyId;
    }

    public Set<UUID> getRoleIds() {
        return Set.copyOf(roleIds);
    }

    public MembershipStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}