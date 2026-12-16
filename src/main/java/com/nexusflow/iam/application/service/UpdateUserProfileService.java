
package com.nexusflow.iam.application.service;

import com.nexusflow.iam.application.exception.UserAlreadyExistsException;
import com.nexusflow.iam.application.port.in.UpdateUserProfileUseCase;
import com.nexusflow.iam.application.port.out.CurrentUserProvider;
import com.nexusflow.iam.domain.model.User;
import com.nexusflow.iam.domain.model.valueobject.Email;
import com.nexusflow.iam.domain.model.valueobject.FullName;
import com.nexusflow.iam.domain.repository.UserRepository;
import com.nexusflow.iam.application.exception.UserProfileAccessDeniedException;
import java.util.UUID;

public class UpdateUserProfileService implements UpdateUserProfileUseCase {

    private final UserRepository userRepository;
    private final CurrentUserProvider currentUserProvider;

    public UpdateUserProfileService(
            UserRepository userRepository,
            CurrentUserProvider currentUserProvider) {
        this.userRepository = userRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    public User execute(Command command) {

        UUID authenticatedUserId = currentUserProvider.getCurrentUser()
                .orElseThrow(() -> new IllegalStateException(
                        "Authenticated user context not found"))
                .userId();

        if (!authenticatedUserId.equals(command.userId())) {
            throw new UserProfileAccessDeniedException();
        }

        User user = userRepository.findById(command.userId())
                .orElseThrow(() -> new UserNotFoundException(command.userId()));

        Email newEmail = new Email(command.email());

        if (!user.getEmail().equals(newEmail)
                && userRepository.existsByEmailAndIdNot(
                        newEmail,
                        user.getId())) {
            throw new UserAlreadyExistsException();
        }

        user.updateFullName(new FullName(command.fullName()));
        user.updateEmail(newEmail);

        return userRepository.save(user);
    }
}