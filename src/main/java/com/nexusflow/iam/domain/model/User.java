
package com.nexusflow.iam.domain.model;

import com.nexusflow.iam.domain.model.enums.UserStatus;
import com.nexusflow.iam.domain.model.valueobject.Email;
import com.nexusflow.iam.domain.model.valueobject.FullName;
import com.nexusflow.iam.domain.model.valueobject.PasswordHash;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class User {

    private final UUID id;
    private FullName fullName;
    private Email email;
    private PasswordHash passwordHash;
    private UserStatus status;
    private final Instant createdAt;

    private User(
            UUID id,
            FullName fullName,
            Email email,
            PasswordHash passwordHash,
            UserStatus status,
            Instant createdAt) {
        this.id = Objects.requireNonNull(id);
        this.fullName = Objects.requireNonNull(fullName);
        this.email = Objects.requireNonNull(email);
        this.passwordHash = Objects.requireNonNull(passwordHash);
        this.status = Objects.requireNonNull(status);
        this.createdAt = Objects.requireNonNull(createdAt);
    }

    public static User create(
            FullName fullName,
            Email email,
            PasswordHash passwordHash) {
        return new User(
                UUID.randomUUID(),
                fullName,
                email,
                passwordHash,
                UserStatus.ACTIVE,
                Instant.now());
    }

    public void updateFullName(FullName fullName) {
        this.fullName = Objects.requireNonNull(fullName);
    }

    public void updateEmail(Email email) {
        this.email = Objects.requireNonNull(email);
    }

    public void changePassword(PasswordHash newPasswordHash) {
        this.passwordHash = Objects.requireNonNull(newPasswordHash);
    }

    public void block() {
        if (status == UserStatus.BLOCKED) {
            throw new IllegalStateException(
                    "User is already blocked");
        }

        this.status = UserStatus.BLOCKED;
    }

    public void deactivate() {
        if (status == UserStatus.INACTIVE) {
            throw new IllegalStateException(
                    "User is already inactive");
        }

        if (status == UserStatus.BLOCKED) {
            throw new IllegalStateException(
                    "A blocked user cannot be deactivated");
        }

        this.status = UserStatus.INACTIVE;
    }

    public void activate() {
        if (status == UserStatus.ACTIVE) {
            throw new IllegalStateException(
                    "User is already active");
        }

        if (status == UserStatus.BLOCKED) {
            throw new IllegalStateException(
                    "A blocked user must be explicitly unblocked");
        }

        this.status = UserStatus.ACTIVE;
    }

    public void unblock() {
        if (status != UserStatus.BLOCKED) {
            throw new IllegalStateException(
                    "Only blocked users can be unblocked");
        }

        this.status = UserStatus.ACTIVE;
    }

    public static User reconstitute(
            UUID id,
            FullName fullName,
            Email email,
            PasswordHash passwordHash,
            UserStatus status,
            Instant createdAt) {
        return new User(
                id,
                fullName,
                email,
                passwordHash,
                status,
                createdAt);
    }

    public boolean canAuthenticate() {
        return status == UserStatus.ACTIVE;
    }

    public UUID getId() {
        return id;
    }

    public FullName getFullName() {
        return fullName;
    }

    public Email getEmail() {
        return email;
    }

    public PasswordHash getPasswordHash() {
        return passwordHash;
    }

    public UserStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}