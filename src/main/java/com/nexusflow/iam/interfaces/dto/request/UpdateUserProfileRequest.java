
package com.nexusflow.iam.interfaces.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateUserProfileRequest(

        @NotBlank(message = "Full name is required") @Size(min = 3, max = 120, message = "Full name must contain between 3 and 120 characters") String fullName,

        @NotBlank(message = "Email is required") @Email(message = "Invalid email format") @Size(max = 254, message = "Email cannot exceed 254 characters") String email) {
}