
package com.nexusflow.iam.application.port.in;

import java.util.UUID;

public interface ActivateUserUseCase {

    void execute(UUID userId);
}