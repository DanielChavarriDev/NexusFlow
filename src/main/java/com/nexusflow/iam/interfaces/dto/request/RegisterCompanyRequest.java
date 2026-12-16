package com.nexusflow.iam.interfaces.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterCompanyRequest(

        @NotBlank(message = "Business name is required") @Size(min = 3, max = 150, message = "Business name must contain between 3 and 150 characters") @Schema(description = "Legal or commercial name of the company", example = "Nexus Logistics S.A.C.") String businessName,

        @NotBlank(message = "Tax identifier is required") @Pattern(regexp = "\\d{11}", message = "Tax identifier must contain exactly 11 digits") @Schema(description = "Peruvian tax identification number (RUC)", example = "20123456789") String taxIdentifier) {
}