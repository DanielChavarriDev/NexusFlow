
package com.nexusflow.iam.domain.model;

import com.nexusflow.iam.domain.model.enums.CompanyStatus;
import com.nexusflow.iam.domain.model.valueobject.TaxIdentifier;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class Company {

    private final UUID id;
    private final String businessName;
    private final TaxIdentifier taxIdentifier;
    private CompanyStatus status;
    private final Instant createdAt;

    private Company(
            UUID id,
            String businessName,
            TaxIdentifier taxIdentifier,
            CompanyStatus status,
            Instant createdAt) {
        this.id = Objects.requireNonNull(id);
        this.businessName = validateBusinessName(businessName);
        this.taxIdentifier = Objects.requireNonNull(taxIdentifier);
        this.status = Objects.requireNonNull(status);
        this.createdAt = Objects.requireNonNull(createdAt);
    }

    public static Company create(
            String businessName,
            TaxIdentifier taxIdentifier) {
        return new Company(
                UUID.randomUUID(),
                businessName,
                taxIdentifier,
                CompanyStatus.ACTIVE,
                Instant.now());
    }

    public void suspend() {
        if (status != CompanyStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Only active companies can be suspended");
        }

        this.status = CompanyStatus.SUSPENDED;
    }

    public void deactivate() {
        if (status == CompanyStatus.INACTIVE) {
            throw new IllegalStateException(
                    "Company is already inactive");
        }

        this.status = CompanyStatus.INACTIVE;
    }

    public void activate() {
        if (status == CompanyStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Company is already active");
        }

        this.status = CompanyStatus.ACTIVE;
    }

    private String validateBusinessName(String businessName) {
        Objects.requireNonNull(
                businessName,
                "Business name cannot be null");

        String normalized = businessName.trim();

        if (normalized.length() < 3 || normalized.length() > 150) {
            throw new IllegalArgumentException(
                    "Business name must contain between 3 and 150 characters");
        }

        return normalized;
    }

    public static Company reconstitute(
            UUID id,
            String businessName,
            TaxIdentifier taxIdentifier,
            CompanyStatus status,
            Instant createdAt) {
        return new Company(
                id,
                businessName,
                taxIdentifier,
                status,
                createdAt);
    }

    public UUID getId() {
        return id;
    }

    public String getBusinessName() {
        return businessName;
    }

    public TaxIdentifier getTaxIdentifier() {
        return taxIdentifier;
    }

    public CompanyStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}