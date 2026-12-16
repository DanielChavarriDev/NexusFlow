
package com.nexusflow.iam.interfaces.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(name = "AuthenticationResponse", description = "Authentication result containing the user's access token")
public record AuthenticationResponse(

                @Schema(description = "Unique identifier of the authenticated user", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6") UUID userId,

                @Schema(description = "Unique identifier of the authenticated company", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6") UUID companyId,

                @Schema(description = "JWT access token issued after successful authentication", example = "eyJhbGciOiJIUzI1NiJ9...", accessMode = Schema.AccessMode.READ_ONLY) String accessToken,

                @Schema(description = "Token authentication scheme", example = "Bearer") String tokenType,

                @Schema(description = "Access token lifetime in seconds", example = "900") long expiresIn

) {
}