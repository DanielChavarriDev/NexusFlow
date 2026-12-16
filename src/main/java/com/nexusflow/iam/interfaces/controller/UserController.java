
package com.nexusflow.iam.interfaces.controller;

import com.nexusflow.iam.application.port.in.GetCompanyUsersUseCase;
import com.nexusflow.iam.application.port.in.GetUserByIdUseCase;
import com.nexusflow.iam.application.port.in.RegisterUserUseCase;
import com.nexusflow.iam.application.port.in.UpdateUserProfileUseCase;
import com.nexusflow.iam.domain.model.User;
import com.nexusflow.iam.interfaces.dto.request.RegisterUserRequest;
import com.nexusflow.iam.interfaces.dto.request.UpdateUserProfileRequest;
import com.nexusflow.iam.interfaces.dto.response.UserResponse;
import com.nexusflow.iam.application.port.in.ActivateUserUseCase;
import com.nexusflow.iam.application.port.in.DeactivateUserUseCase;
import com.nexusflow.iam.application.port.in.BlockUserUseCase;
import com.nexusflow.iam.application.port.in.UnblockUserUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/iam/users")
@Tag(name = "User Management", description = "User registration and management")
public class UserController {

    private final RegisterUserUseCase registerUserUseCase;
    private final GetCompanyUsersUseCase getCompanyUsersUseCase;
    private final GetUserByIdUseCase getUserByIdUseCase;
    private final UpdateUserProfileUseCase updateUserProfileUseCase;
    private final ActivateUserUseCase activateUserUseCase;
    private final DeactivateUserUseCase deactivateUserUseCase;
    private final BlockUserUseCase blockUserUseCase;
    private final UnblockUserUseCase unblockUserUseCase;

    public UserController(
            RegisterUserUseCase registerUserUseCase,
            GetCompanyUsersUseCase getCompanyUsersUseCase,
            GetUserByIdUseCase getUserByIdUseCase,
            UpdateUserProfileUseCase updateUserProfileUseCase,
            ActivateUserUseCase activateUserUseCase,
            DeactivateUserUseCase deactivateUserUseCase,
            BlockUserUseCase blockUserUseCase,
            UnblockUserUseCase unblockUserUseCase) {

        this.registerUserUseCase = registerUserUseCase;
        this.getCompanyUsersUseCase = getCompanyUsersUseCase;
        this.getUserByIdUseCase = getUserByIdUseCase;
        this.updateUserProfileUseCase = updateUserProfileUseCase;
        this.activateUserUseCase = activateUserUseCase;
        this.deactivateUserUseCase = deactivateUserUseCase;
        this.blockUserUseCase = blockUserUseCase;
        this.unblockUserUseCase = unblockUserUseCase;
    }

    @PostMapping
    @Operation(summary = "Register a user")
    public ResponseEntity<UserResponse> registerUser(
            @Valid @RequestBody RegisterUserRequest request) {

        RegisterUserUseCase.Command command = new RegisterUserUseCase.Command(
                request.fullName(),
                request.email(),
                request.password());

        User user = registerUserUseCase.execute(command);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(UserResponse.fromDomain(user));
    }

    @GetMapping
    @Operation(summary = "Get company users")
    public ResponseEntity<List<UserResponse>> getCompanyUsers() {

        List<UserResponse> users = getCompanyUsersUseCase.execute()
                .stream()
                .map(UserResponse::fromDomain)
                .toList();

        return ResponseEntity.ok(users);
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Get user by ID")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable UUID userId) {

        User user = getUserByIdUseCase.execute(userId);

        return ResponseEntity.ok(UserResponse.fromDomain(user));
    }

    @PutMapping("/{userId}")
    @Operation(summary = "Update user profile", description = "Allows an authenticated user to update their own profile")
    public ResponseEntity<UserResponse> updateUserProfile(
            @PathVariable UUID userId,
            @Valid @RequestBody UpdateUserProfileRequest request) {

        UpdateUserProfileUseCase.Command command = new UpdateUserProfileUseCase.Command(
                userId,
                request.fullName(),
                request.email());

        User updatedUser = updateUserProfileUseCase.execute(command);

        return ResponseEntity.ok(UserResponse.fromDomain(updatedUser));
    }

    @PatchMapping("/{userId}/activate")
    @Operation(summary = "Activate user account")
    public ResponseEntity<Void> activateUser(
            @PathVariable UUID userId) {

        activateUserUseCase.execute(userId);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{userId}/deactivate")
    @Operation(summary = "Deactivate user account")
    public ResponseEntity<Void> deactivateUser(
            @PathVariable UUID userId) {

        deactivateUserUseCase.execute(userId);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{userId}/block")
    @Operation(summary = "Block user account")
    public ResponseEntity<Void> blockUser(
            @PathVariable UUID userId) {

        blockUserUseCase.execute(userId);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{userId}/unblock")
    @Operation(summary = "Unblock user account")
    public ResponseEntity<Void> unblockUser(
            @PathVariable UUID userId) {

        unblockUserUseCase.execute(userId);

        return ResponseEntity.noContent().build();
    }
}