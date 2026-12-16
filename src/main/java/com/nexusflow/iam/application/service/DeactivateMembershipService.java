
package com.nexusflow.iam.application.service;

import com.nexusflow.iam.application.port.in.DeactivateMembershipUseCase;
import com.nexusflow.iam.application.port.out.CurrentUserProvider;
import com.nexusflow.iam.domain.model.Membership;
import com.nexusflow.iam.domain.repository.MembershipRepository;

import java.util.Objects;

public class DeactivateMembershipService
        implements DeactivateMembershipUseCase {

    private final MembershipRepository membershipRepository;
    private final CurrentUserProvider currentUserProvider;

    public DeactivateMembershipService(
            MembershipRepository membershipRepository,
            CurrentUserProvider currentUserProvider) {

        this.membershipRepository = Objects.requireNonNull(membershipRepository);
        this.currentUserProvider = Objects.requireNonNull(currentUserProvider);
    }

    @Override
    public Membership execute(Command command) {

        Objects.requireNonNull(command, "Command cannot be null");

        var currentUser = currentUserProvider.getCurrentUser()
                .orElseThrow(() -> new IllegalStateException(
                        "Authenticated user context is unavailable"));

        Membership membership = membershipRepository.findById(
                command.membershipId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Membership not found"));

        if (!membership.getCompanyId().equals(currentUser.companyId())) {
            throw new SecurityException(
                    "Cannot deactivate memberships outside the current company");
        }

        membership.deactivate();

        return membershipRepository.save(membership);
    }
}