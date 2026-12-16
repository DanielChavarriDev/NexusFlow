
package com.nexusflow.iam.interfaces.dto.response;

import com.nexusflow.iam.domain.model.User;
import com.nexusflow.iam.domain.model.enums.UserStatus;

import java.time.Instant;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String fullName,
        String email,
        UserStatus status,
        Instant createdAt) {

    public static UserResponse fromDomain(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName().value(),
                user.getEmail().value(),
                user.getStatus(),
                user.getCreatedAt());
    }
}