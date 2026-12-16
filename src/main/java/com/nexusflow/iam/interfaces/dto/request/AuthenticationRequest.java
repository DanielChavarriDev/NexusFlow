
package com.nexusflow.iam.interfaces.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

@Schema(name = "AuthenticationRequest", description = "Credentials required to authenticate a user within a company")
public record AuthenticationRequest(

                @Schema(description = "User's registered email address", example = "admin@nexusflow.com", requiredMode = Schema.RequiredMode.REQUIRED) @NotBlank(message = "Email is required") @Email(message = "Email format is invalid") String email,

                @Schema(description = "User's account password", example = "SecurePassword123!", format = "password", requiredMode = Schema.RequiredMode.REQUIRED) @NotBlank(message = "Password is required") String password,

                @Schema(description = "Unique identifier of the company the user wants to access", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6", requiredMode = Schema.RequiredMode.REQUIRED) @NotNull(message = "Company ID is required") UUID companyId

) {
}