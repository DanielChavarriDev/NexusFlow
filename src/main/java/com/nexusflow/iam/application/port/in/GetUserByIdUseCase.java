
package com.nexusflow.iam.application.port.in;

import com.nexusflow.iam.domain.model.User;

import java.util.UUID;

public interface GetUserByIdUseCase {

    User execute(UUID userId);
}