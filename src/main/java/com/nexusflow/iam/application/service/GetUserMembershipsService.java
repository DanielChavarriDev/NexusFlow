package com.nexusflow.iam.application.service;

import com.nexusflow.iam.application.port.in.GetUserMembershipsUseCase;
import com.nexusflow.iam.application.port.out.CurrentUserProvider;
import com.nexusflow.iam.domain.model.Membership;
import com.nexusflow.iam.domain.repository.MembershipRepository;

import java.util.List;
import java.util.UUID;

public class GetUserMembershipsService implements GetUserMembershipsUseCase {

    private final MembershipRepository membershipRepository;
    private final CurrentUserProvider currentUserProvider;

    public GetUserMembershipsService(
            MembershipRepository membershipRepository,
            CurrentUserProvider currentUserProvider) {
        this.membershipRepository = membershipRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    public List<Membership> execute(UUID userId) {

        UUID companyId = currentUserProvider.getCurrentUser()
                .orElseThrow(() -> new IllegalStateException(
                        "Authenticated company context is required"))
                .companyId();

        return membershipRepository.findByUserIdAndCompanyId(userId, companyId)
                .map(List::of)
                .orElseGet(List::of);
    }
}