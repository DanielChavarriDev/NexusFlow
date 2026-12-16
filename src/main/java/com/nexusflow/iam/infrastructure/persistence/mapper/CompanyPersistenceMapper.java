
package com.nexusflow.iam.infrastructure.persistence.mapper;

import com.nexusflow.iam.domain.model.Company;
import com.nexusflow.iam.domain.model.valueobject.TaxIdentifier;
import com.nexusflow.iam.infrastructure.persistence.entity.CompanyJpaEntity;

public class CompanyPersistenceMapper {

    public CompanyJpaEntity toPersistence(Company company) {
        return new CompanyJpaEntity(
                company.getId(),
                company.getBusinessName(),
                company.getTaxIdentifier().value(),
                company.getStatus(),
                company.getCreatedAt());
    }

    public Company toDomain(CompanyJpaEntity entity) {
        return Company.reconstitute(
                entity.getId(),
                entity.getBusinessName(),
                new TaxIdentifier(entity.getTaxIdentifier()),
                entity.getStatus(),
                entity.getCreatedAt());
    }
}