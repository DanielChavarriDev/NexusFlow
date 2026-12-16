
package com.nexusflow.iam.infrastructure.persistence.repository.adapter;

import com.nexusflow.iam.domain.model.Company;
import com.nexusflow.iam.domain.repository.CompanyRepository;
import com.nexusflow.iam.domain.model.valueobject.TaxIdentifier;
import com.nexusflow.iam.infrastructure.persistence.mapper.CompanyPersistenceMapper;
import com.nexusflow.iam.infrastructure.persistence.repository.jpa.CompanyJpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Repository
@Transactional(readOnly = true)
public class CompanyRepositoryAdapter implements CompanyRepository {

    private final CompanyJpaRepository jpaRepository;
    private final CompanyPersistenceMapper mapper;

    public CompanyRepositoryAdapter(
            CompanyJpaRepository jpaRepository,
            CompanyPersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public Company save(Company company) {
        var entity = mapper.toPersistence(company);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<Company> findById(UUID id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Company> findByTaxIdentifier(TaxIdentifier taxIdentifier) {
        return jpaRepository.findByTaxIdentifier(taxIdentifier.value())
                .map(mapper::toDomain);
    }

    @Override
    public boolean existsByTaxIdentifier(TaxIdentifier taxIdentifier) {
        return jpaRepository.existsByTaxIdentifier(taxIdentifier.value());
    }
}