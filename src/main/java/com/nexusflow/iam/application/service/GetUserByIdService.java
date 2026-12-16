
package com.nexusflow.iam.application.service;

import com.nexusflow.iam.application.port.in.GetUserByIdUseCase;
import com.nexusflow.iam.application.port.out.CurrentUserProvider;
import com.nexusflow.iam.domain.model.User;
import com.nexusflow.iam.domain.repository.UserRepository;

import java.util.UUID;

public class GetUserByIdService implements GetUserByIdUseCase {

    private final UserRepository userRepository;
    private final CurrentUserProvider currentUserProvider;

    public GetUserByIdService(
            UserRepository userRepository,
            CurrentUserProvider currentUserProvider) {
        this.userRepository = userRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    public User execute(UUID userId) {
        UUID companyId = currentUserProvider.getCurrentUser()
                .orElseThrow(() -> new IllegalStateException(
                        "Authenticated user context not found"))
                .companyId();

        return userRepository.findByIdAndCompanyId(userId, companyId)
                .orElseThrow(() -> new UserNotFoundException(userId));
    }
}