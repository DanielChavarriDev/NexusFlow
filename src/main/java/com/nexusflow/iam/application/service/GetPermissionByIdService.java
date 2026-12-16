
package com.nexusflow.iam.application.service;

import com.nexusflow.iam.application.port.in.GetPermissionByIdUseCase;
import com.nexusflow.iam.domain.model.Permission;
import com.nexusflow.iam.domain.repository.PermissionRepository;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public class GetPermissionByIdService implements GetPermissionByIdUseCase {

    private static final Set<String> PLATFORM_ONLY_PERMISSIONS = Set.of(
            "IAM.USER_ACTIVATE",
            "IAM.USER_DEACTIVATE",
            "IAM.USER_BLOCK",
            "IAM.USER_UNBLOCK");

    private final PermissionRepository permissionRepository;

    public GetPermissionByIdService(
            PermissionRepository permissionRepository) {
        this.permissionRepository = Objects.requireNonNull(permissionRepository);
    }

    @Override
    public Permission execute(UUID permissionId) {
        Objects.requireNonNull(permissionId, "Permission ID cannot be null");

        Permission permission = permissionRepository.findById(permissionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Permission not found"));

        if (PLATFORM_ONLY_PERMISSIONS.contains(permission.getCode())) {
            throw new IllegalArgumentException("Permission not found");
        }

        return permission;
    }
}
