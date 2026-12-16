
package com.nexusflow.iam.application.port.in;

import java.util.Set;
import java.util.UUID;

public interface CreateRoleUseCase {

    UUID execute(Command command);

    record Command(
            String name,
            String description,
            Set<UUID> permissionIds
    ) {
        public Command {
            permissionIds = permissionIds == null
                    ? Set.of()
                    : Set.copyOf(permissionIds);
        }
    }
}