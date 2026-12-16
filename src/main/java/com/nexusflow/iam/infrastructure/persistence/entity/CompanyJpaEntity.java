
package com.nexusflow.iam.infrastructure.persistence.entity;

import com.nexusflow.iam.domain.model.enums.CompanyStatus;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "companies", schema = "iam")
public class CompanyJpaEntity {

    @Id
    private UUID id;

    @Column(name = "business_name", nullable = false, length = 150)
    private String businessName;

    @Column(name = "tax_identifier", nullable = false, unique = true, length = 11)
    private String taxIdentifier;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CompanyStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected CompanyJpaEntity() {
    }

    public CompanyJpaEntity(
            UUID id,
            String businessName,
            String taxIdentifier,
            CompanyStatus status,
            Instant createdAt) {
        this.id = id;
        this.businessName = businessName;
        this.taxIdentifier = taxIdentifier;
        this.status = status;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public String getBusinessName() {
        return businessName;
    }

    public String getTaxIdentifier() {
        return taxIdentifier;
    }

    public CompanyStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}