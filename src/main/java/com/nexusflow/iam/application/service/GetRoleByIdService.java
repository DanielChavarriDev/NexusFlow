
package com.nexusflow.iam.application.service;

import com.nexusflow.iam.application.exception.RoleNotFoundException;
import com.nexusflow.iam.application.port.in.GetRoleByIdUseCase;
import com.nexusflow.iam.application.port.out.CurrentUserProvider;
import com.nexusflow.iam.domain.model.Role;
import com.nexusflow.iam.domain.repository.RoleRepository;

import java.util.Objects;
import java.util.UUID;

public class GetRoleByIdService implements GetRoleByIdUseCase {

    private static final String SUPER_ADMIN_ROLE = "SUPER_ADMIN";

    private final RoleRepository roleRepository;
    private final CurrentUserProvider currentUserProvider;

    public GetRoleByIdService(
            RoleRepository roleRepository,
            CurrentUserProvider currentUserProvider) {

        this.roleRepository = Objects.requireNonNull(roleRepository);
        this.currentUserProvider = Objects.requireNonNull(currentUserProvider);
    }

    @Override
    public Role execute(UUID roleId) {

        Objects.requireNonNull(roleId, "Role ID cannot be null");

        var currentUser = currentUserProvider.getCurrentUser()
                .orElseThrow(() -> new IllegalStateException(
                        "Authenticated company context is required"));

        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new RoleNotFoundException(roleId));

        // Platform roles are visible except SUPER_ADMIN.
        if (role.isPlatformRole()) {
            if (SUPER_ADMIN_ROLE.equals(role.getName())) {
                throw new RoleNotFoundException(roleId);
            }

            return role;
        }

        // Company roles are visible only to their owning company.
        if (role.isCompanyRole()
                && role.belongsToCompany(currentUser.companyId())) {
            return role;
        }

        throw new RoleNotFoundException(roleId);
    }
}