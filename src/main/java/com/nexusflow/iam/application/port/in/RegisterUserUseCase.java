
package com.nexusflow.iam.application.port.in;

import com.nexusflow.iam.domain.model.User;

public interface RegisterUserUseCase {

    User execute(Command command);

    record Command(
            String fullName,
            String email,
            String password) {
    }
}