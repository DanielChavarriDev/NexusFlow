
package com.nexusflow.iam.application.service;

import com.nexusflow.iam.application.exception.UserStatusConflictException;
import com.nexusflow.iam.application.port.in.ActivateUserUseCase;
import com.nexusflow.iam.domain.model.User;
import com.nexusflow.iam.domain.repository.UserRepository;

import java.util.UUID;

public class ActivateUserService implements ActivateUserUseCase {

    private final UserRepository userRepository;

    public ActivateUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void execute(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        try {
            user.activate();
        } catch (IllegalStateException exception) {
            throw new UserStatusConflictException(exception.getMessage());
        }

        userRepository.save(user);
    }
}