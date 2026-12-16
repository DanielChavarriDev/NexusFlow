
package com.nexusflow.iam.application.port.in;

import java.util.UUID;

public interface BlockUserUseCase {

    void execute(UUID userId);
}