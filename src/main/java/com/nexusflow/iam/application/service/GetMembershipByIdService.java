package com.nexusflow.iam.application.service;

import com.nexusflow.iam.application.port.in.GetMembershipByIdUseCase;
import com.nexusflow.iam.application.port.out.CurrentUserProvider;
import com.nexusflow.iam.domain.model.Membership;
import com.nexusflow.iam.domain.repository.MembershipRepository;

import java.util.UUID;

public class GetMembershipByIdService implements GetMembershipByIdUseCase {

    private final MembershipRepository membershipRepository;
    private final CurrentUserProvider currentUserProvider;

    public GetMembershipByIdService(
            MembershipRepository membershipRepository,
            CurrentUserProvider currentUserProvider) {
        this.membershipRepository = membershipRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    public Membership execute(UUID membershipId) {

        UUID companyId = currentUserProvider.getCurrentUser()
                .orElseThrow(() -> new IllegalStateException(
                        "Authenticated company context is required"))
                .companyId();

        Membership membership = membershipRepository.findById(membershipId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Membership not found"));

        if (!membership.getCompanyId().equals(companyId)) {
            throw new IllegalArgumentException("Membership not found");
        }

        return membership;
    }
}