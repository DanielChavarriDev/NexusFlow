
package com.nexusflow.iam.application.service;

import com.nexusflow.iam.application.exception.RoleAssignmentNotAllowedException;
import com.nexusflow.iam.application.port.in.AssignRoleUseCase;
import com.nexusflow.iam.application.port.out.CurrentUserProvider;
import com.nexusflow.iam.domain.model.Membership;
import com.nexusflow.iam.domain.model.Role;
import com.nexusflow.iam.domain.repository.MembershipRepository;
import com.nexusflow.iam.domain.repository.RoleRepository;

import java.util.Objects;
import java.util.UUID;

public class AssignRoleService implements AssignRoleUseCase {

    private static final String SUPER_ADMIN_ROLE = "SUPER_ADMIN";

    private final MembershipRepository membershipRepository;
    private final RoleRepository roleRepository;
    private final CurrentUserProvider currentUserProvider;

    public AssignRoleService(
            MembershipRepository membershipRepository,
            RoleRepository roleRepository,
            CurrentUserProvider currentUserProvider) {

        this.membershipRepository = Objects.requireNonNull(membershipRepository);
        this.roleRepository = Objects.requireNonNull(roleRepository);
        this.currentUserProvider = Objects.requireNonNull(currentUserProvider);
    }

    @Override
    public void execute(Command command) {

        Objects.requireNonNull(command, "Command cannot be null");

        UUID companyId = currentUserProvider.getCurrentUser()
                .orElseThrow(() -> new IllegalStateException(
                        "Authenticated company context is required"))
                .companyId();

        Membership membership = membershipRepository
                .findById(command.membershipId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Membership not found"));

        // Ensure the membership belongs to the authenticated company.
        if (!membership.getCompanyId().equals(companyId)) {
            throw new IllegalArgumentException("Membership not found");
        }

        Role role = roleRepository.findById(command.roleId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Role not found"));

        // Platform administrator privileges cannot be assigned by companies.
        if (role.isPlatformRole()
                && SUPER_ADMIN_ROLE.equals(role.getName())) {

            throw new RoleAssignmentNotAllowedException(
                    "The SUPER_ADMIN role cannot be assigned through company role management");
        }

        // Company roles can only be assigned within their owning company.
        if (role.isCompanyRole()
                && !role.belongsToCompany(companyId)) {

            throw new RoleAssignmentNotAllowedException(
                    "A company cannot assign roles belonging to another company");
        }

        // Assign the validated role to the membership.
        membership.assignRole(role.getId());

        membershipRepository.save(membership);
    }
}