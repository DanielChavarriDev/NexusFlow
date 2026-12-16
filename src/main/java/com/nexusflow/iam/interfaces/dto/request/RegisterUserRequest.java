
package com.nexusflow.iam.interfaces.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterUserRequest(

        @NotBlank(message = "Full name is required") @Size(min = 3, max = 120, message = "Full name must contain between 3 and 120 characters") @Schema(example = "Daniel Chavarri") String fullName,

        @NotBlank(message = "Email is required") @Email(message = "Email format is invalid") @Size(max = 254, message = "Email cannot exceed 254 characters") @Schema(example = "daniel@example.com") String email,

        @NotBlank(message = "Password is required") @Size(min = 12, message = "Password must contain at least 12 characters") @Schema(example = "SecurePassword123!", description = "User password. Minimum 12 characters.") String password) {
}