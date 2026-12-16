
package com.nexusflow.iam.application.service;

import com.nexusflow.iam.application.exception.UserAlreadyExistsException;
import com.nexusflow.iam.application.port.in.RegisterUserUseCase;
import com.nexusflow.iam.application.port.out.CurrentUserProvider;
import com.nexusflow.iam.application.port.out.PasswordHasher;
import com.nexusflow.iam.domain.model.Company;
import com.nexusflow.iam.domain.model.Membership;
import com.nexusflow.iam.domain.model.User;
import com.nexusflow.iam.domain.model.valueobject.Email;
import com.nexusflow.iam.domain.model.valueobject.FullName;
import com.nexusflow.iam.domain.model.valueobject.PasswordHash;
import com.nexusflow.iam.domain.repository.CompanyRepository;
import com.nexusflow.iam.domain.repository.MembershipRepository;
import com.nexusflow.iam.domain.repository.UserRepository;
import com.nexusflow.iam.domain.service.MembershipDomainService;

import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

public class RegisterUserService implements RegisterUserUseCase {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final MembershipRepository membershipRepository;
    private final MembershipDomainService membershipDomainService;
    private final PasswordHasher passwordHasher;
    private final CurrentUserProvider currentUserProvider;

    public RegisterUserService(
            UserRepository userRepository,
            CompanyRepository companyRepository,
            MembershipRepository membershipRepository,
            MembershipDomainService membershipDomainService,
            PasswordHasher passwordHasher,
            CurrentUserProvider currentUserProvider) {

        this.userRepository = Objects.requireNonNull(userRepository);
        this.companyRepository = Objects.requireNonNull(companyRepository);
        this.membershipRepository = Objects.requireNonNull(membershipRepository);
        this.membershipDomainService = Objects.requireNonNull(membershipDomainService);
        this.passwordHasher = Objects.requireNonNull(passwordHasher);
        this.currentUserProvider = Objects.requireNonNull(currentUserProvider);
    }

    @Override
    @Transactional
    public User execute(Command command) {

        Objects.requireNonNull(command, "Command cannot be null");

        var currentUser = currentUserProvider.getCurrentUser()
                .orElseThrow(() -> new IllegalStateException(
                        "Authenticated user context is unavailable"));

        Company company = companyRepository.findById(currentUser.companyId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Company not found"));

        Email email = new Email(command.email());

        if (userRepository.existsByEmail(email)) {
            throw new UserAlreadyExistsException();
        }

        FullName fullName = new FullName(command.fullName());

        String hashedPassword = passwordHasher.hash(command.password());

        User user = User.create(
                fullName,
                email,
                new PasswordHash(hashedPassword));

        User savedUser = userRepository.save(user);

        Membership membership = membershipDomainService.createMembership(
                savedUser,
                company);

        membershipRepository.save(membership);

        return savedUser;
    }
}