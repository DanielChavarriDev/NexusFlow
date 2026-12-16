package com.nexusflow.iam.infrastructure.persistence.repository.jpa;

import com.nexusflow.iam.infrastructure.persistence.entity.CompanyJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CompanyJpaRepository
        extends JpaRepository<CompanyJpaEntity, UUID> {

    Optional<CompanyJpaEntity> findByTaxIdentifier(String taxIdentifier);

    boolean existsByTaxIdentifier(String taxIdentifier);
}