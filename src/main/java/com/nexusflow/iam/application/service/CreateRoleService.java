
package com.nexusflow.iam.application.service;

import com.nexusflow.iam.application.exception.PermissionNotFoundException;
import com.nexusflow.iam.application.exception.RoleAlreadyExistsException;
import com.nexusflow.iam.application.port.in.CreateRoleUseCase;
import com.nexusflow.iam.application.port.out.CurrentUserProvider;
import com.nexusflow.iam.domain.model.Permission;
import com.nexusflow.iam.domain.model.Role;
import com.nexusflow.iam.domain.repository.PermissionRepository;
import com.nexusflow.iam.domain.repository.RoleRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public class CreateRoleService implements CreateRoleUseCase {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final CurrentUserProvider currentUserProvider;

    public CreateRoleService(
            RoleRepository roleRepository,
            PermissionRepository permissionRepository,
            CurrentUserProvider currentUserProvider
    ) {
        this.roleRepository = Objects.requireNonNull(roleRepository);
        this.permissionRepository = Objects.requireNonNull(permissionRepository);
        this.currentUserProvider = Objects.requireNonNull(currentUserProvider);
    }

    @Override
    public UUID execute(Command command) {

        Objects.requireNonNull(command, "Command cannot be null");

        UUID companyId = currentUserProvider.getCurrentUser()
                .orElseThrow(() -> new IllegalStateException(
                        "Authenticated company context is required"
                ))
                .companyId();

        if (roleRepository.existsCompanyRoleByName(
                command.name(), companyId
        )) {
            throw new RoleAlreadyExistsException(
                    "A role with this name already exists in the company"
            );
        }

        Set<UUID> requestedPermissionIds = command.permissionIds();

        if (!requestedPermissionIds.isEmpty()) {

            List<UUID> permissionIds = List.copyOf(requestedPermissionIds);

            List<Permission> existingPermissions =
                    permissionRepository.findAllByIds(permissionIds);

            Set<UUID> existingPermissionIds = new HashSet<>();

            for (Permission permission : existingPermissions) {
                existingPermissionIds.add(permission.getId());
            }

            if (!existingPermissionIds.containsAll(requestedPermissionIds)) {
                throw new PermissionNotFoundException(
                        "One or more permissions do not exist"
                );
            }
        }

        Role role = Role.createCompanyRole(
                command.name(),
                command.description(),
                companyId
        );

        for (UUID permissionId : requestedPermissionIds) {
            role.assignPermission(permissionId);
        }

        Role savedRole = roleRepository.save(role);

        return savedRole.getId();
    }
}