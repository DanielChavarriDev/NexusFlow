package com.nexusflow.iam.interfaces.dto.response;

import com.nexusflow.iam.domain.model.Company;
import com.nexusflow.iam.domain.model.enums.CompanyStatus;

import java.time.Instant;
import java.util.UUID;

public record CompanyResponse(
        UUID id,
        String businessName,
        String taxIdentifier,
        CompanyStatus status,
        Instant createdAt) {

    public static CompanyResponse fromDomain(Company company) {
        return new CompanyResponse(
                company.getId(),
                company.getBusinessName(),
                company.getTaxIdentifier().value(),
                company.getStatus(),
                company.getCreatedAt());
    }
}