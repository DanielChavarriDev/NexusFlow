
package com.nexusflow.iam.application.service;

import com.nexusflow.iam.application.exception.UserStatusConflictException;
import com.nexusflow.iam.application.port.in.UnblockUserUseCase;
import com.nexusflow.iam.domain.model.User;
import com.nexusflow.iam.domain.repository.UserRepository;

import java.util.UUID;

public class UnblockUserService implements UnblockUserUseCase {

    private final UserRepository userRepository;

    public UnblockUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void execute(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        try {
            user.unblock();
        } catch (IllegalStateException exception) {
            throw new UserStatusConflictException(exception.getMessage());
        }

        userRepository.save(user);
    }
}