
package com.nexusflow.iam.application.port.in;

import com.nexusflow.iam.domain.model.Role;

import java.util.UUID;

public interface GetRoleByIdUseCase {

    Role execute(UUID roleId);
}