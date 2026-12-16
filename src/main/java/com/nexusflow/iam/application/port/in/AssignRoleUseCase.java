
package com.nexusflow.iam.application.port.in;

import java.util.UUID;

public interface AssignRoleUseCase {

    void execute(Command command);

    record Command(
            UUID membershipId,
            UUID roleId) {
    }
}