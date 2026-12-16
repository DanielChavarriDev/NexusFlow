
package com.nexusflow.iam.application.port.in;

import com.nexusflow.iam.domain.model.User;

import java.util.UUID;

public interface UpdateUserProfileUseCase {

    User execute(Command command);

    record Command(
            UUID userId,
            String fullName,
            String email) {
    }
}