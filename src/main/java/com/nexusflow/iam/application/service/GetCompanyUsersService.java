
package com.nexusflow.iam.application.service;

import com.nexusflow.iam.application.port.in.GetCompanyUsersUseCase;
import com.nexusflow.iam.application.port.out.CurrentUserProvider;
import com.nexusflow.iam.domain.model.User;
import com.nexusflow.iam.domain.repository.UserRepository;

import java.util.List;
import java.util.UUID;

public class GetCompanyUsersService implements GetCompanyUsersUseCase {

    private final UserRepository userRepository;
    private final CurrentUserProvider currentUserProvider;

    public GetCompanyUsersService(
            UserRepository userRepository,
            CurrentUserProvider currentUserProvider) {
        this.userRepository = userRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    public List<User> execute() {
        UUID companyId = currentUserProvider.getCurrentUser()
                .orElseThrow(() -> new IllegalStateException(
                        "Authenticated user context not found"))
                .companyId();

        return userRepository.findAllByCompanyId(companyId);
    }
}