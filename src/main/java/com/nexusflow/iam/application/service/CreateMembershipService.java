
package com.nexusflow.iam.application.service;

import com.nexusflow.iam.application.port.in.CreateMembershipUseCase;
import com.nexusflow.iam.application.port.out.CurrentUserProvider;
import com.nexusflow.iam.domain.model.Company;
import com.nexusflow.iam.domain.model.Membership;
import com.nexusflow.iam.domain.model.User;
import com.nexusflow.iam.domain.repository.CompanyRepository;
import com.nexusflow.iam.domain.repository.MembershipRepository;
import com.nexusflow.iam.domain.repository.UserRepository;
import com.nexusflow.iam.domain.service.MembershipDomainService;

import java.util.Objects;

public class CreateMembershipService implements CreateMembershipUseCase {

        private final UserRepository userRepository;
        private final CompanyRepository companyRepository;
        private final MembershipRepository membershipRepository;
        private final MembershipDomainService membershipDomainService;
        private final CurrentUserProvider currentUserProvider;

        public CreateMembershipService(
                        UserRepository userRepository,
                        CompanyRepository companyRepository,
                        MembershipRepository membershipRepository,
                        MembershipDomainService membershipDomainService,
                        CurrentUserProvider currentUserProvider) {

                this.userRepository = Objects.requireNonNull(userRepository);
                this.companyRepository = Objects.requireNonNull(companyRepository);
                this.membershipRepository = Objects.requireNonNull(membershipRepository);
                this.membershipDomainService = Objects.requireNonNull(membershipDomainService);
                this.currentUserProvider = Objects.requireNonNull(currentUserProvider);
        }

        @Override
        public Membership execute(Command command) {

                Objects.requireNonNull(command, "Command cannot be null");

                var currentUser = currentUserProvider.getCurrentUser()
                                .orElseThrow(() -> new IllegalStateException(
                                                "Authenticated user context is unavailable"));

                User user = userRepository.findById(command.userId())
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "User not found"));

                Company company = companyRepository.findById(currentUser.companyId())
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Company not found"));

                if (membershipRepository.existsByUserIdAndCompanyId(
                                user.getId(),
                                company.getId())) {
                        throw new IllegalStateException(
                                        "Membership already exists");
                }

                Membership membership = membershipDomainService.createMembership(
                                user,
                                company);

                return membershipRepository.save(membership);
        }
}