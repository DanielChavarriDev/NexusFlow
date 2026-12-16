
package com.nexusflow.iam.application.port.in;

import java.util.UUID;

public interface DeactivateUserUseCase {

    void execute(UUID userId);
}