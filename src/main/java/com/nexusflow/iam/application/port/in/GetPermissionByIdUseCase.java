
package com.nexusflow.iam.application.port.in;

import com.nexusflow.iam.domain.model.Permission;

import java.util.UUID;

public interface GetPermissionByIdUseCase {

    Permission execute(UUID permissionId);
}