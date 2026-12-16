
package com.nexusflow.iam.interfaces.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateMembershipRequest(

                @NotNull(message = "User ID is required") @Schema(example = "cce8a2bf-2e92-47d4-904f-c3e8aa8aa232") UUID userId

) {
}