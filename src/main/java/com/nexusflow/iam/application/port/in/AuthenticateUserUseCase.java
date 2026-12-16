
package com.nexusflow.iam.application.port.in;

import java.util.UUID;

public interface AuthenticateUserUseCase {

    AuthenticationResult execute(Command command);

    record Command(
            String email,
            String password,
            UUID companyId) {
    }

    record AuthenticationResult(
            UUID userId,
            UUID companyId,
            String accessToken,
            String tokenType,
            long expiresIn) {
    }
}