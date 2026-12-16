
package com.nexusflow.iam.application.service;

import com.nexusflow.iam.application.port.in.GetAllRolesUseCase;
import com.nexusflow.iam.application.port.out.CurrentUserProvider;
import com.nexusflow.iam.domain.model.Role;
import com.nexusflow.iam.domain.repository.RoleRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class GetAllRolesService implements GetAllRolesUseCase {

    private static final String SUPER_ADMIN_ROLE = "SUPER_ADMIN";

    private final RoleRepository roleRepository;
    private final CurrentUserProvider currentUserProvider;

    public GetAllRolesService(
            RoleRepository roleRepository,
            CurrentUserProvider currentUserProvider) {

        this.roleRepository = Objects.requireNonNull(roleRepository);
        this.currentUserProvider = Objects.requireNonNull(currentUserProvider);
    }

    @Override
    public List<Role> execute() {

        var currentUser = currentUserProvider.getCurrentUser()
                .orElseThrow(() -> new IllegalStateException(
                        "Authenticated company context is required"));

        List<Role> availableRoles = new ArrayList<>();

        // Include assignable platform roles, excluding SUPER_ADMIN.
        roleRepository.findAllPlatformRoles()
                .stream()
                .filter(role -> !SUPER_ADMIN_ROLE.equals(role.getName()))
                .forEach(availableRoles::add);

        // Include only roles belonging to the authenticated company.
        availableRoles.addAll(
                roleRepository.findAllByCompanyId(currentUser.companyId()));

        return List.copyOf(availableRoles);
    }
}