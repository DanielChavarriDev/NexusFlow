
package com.nexusflow.iam.application.service;

import com.nexusflow.iam.application.exception.UserStatusConflictException;
import com.nexusflow.iam.application.port.in.DeactivateUserUseCase;
import com.nexusflow.iam.domain.model.User;
import com.nexusflow.iam.domain.repository.UserRepository;

import java.util.UUID;

public class DeactivateUserService implements DeactivateUserUseCase {

    private final UserRepository userRepository;

    public DeactivateUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void execute(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        try {
            user.deactivate();
        } catch (IllegalStateException exception) {
            throw new UserStatusConflictException(exception.getMessage());
        }

        userRepository.save(user);
    }
}