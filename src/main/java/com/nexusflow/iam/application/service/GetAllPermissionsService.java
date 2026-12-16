
package com.nexusflow.iam.application.service;

import com.nexusflow.iam.application.port.in.GetAllPermissionsUseCase;
import com.nexusflow.iam.domain.model.Permission;
import com.nexusflow.iam.domain.repository.PermissionRepository;

import java.util.List;
import java.util.Objects;
import java.util.Set;

public class GetAllPermissionsService implements GetAllPermissionsUseCase {

    private static final Set<String> PLATFORM_ONLY_PERMISSIONS = Set.of(
            "IAM.USER_ACTIVATE",
            "IAM.USER_DEACTIVATE",
            "IAM.USER_BLOCK",
            "IAM.USER_UNBLOCK");

    private final PermissionRepository permissionRepository;

    public GetAllPermissionsService(
            PermissionRepository permissionRepository) {
        this.permissionRepository = Objects.requireNonNull(permissionRepository);
    }

    @Override
    public List<Permission> execute() {
        return permissionRepository.findAll()
                .stream()
                .filter(permission -> !PLATFORM_ONLY_PERMISSIONS.contains(permission.getCode()))
                .toList();
    }
}