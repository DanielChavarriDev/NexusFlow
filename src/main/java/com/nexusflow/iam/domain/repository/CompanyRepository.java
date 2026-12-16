
// Define las operaciones necesarias para recuperar y persistir empresas

package com.nexusflow.iam.domain.repository;

import com.nexusflow.iam.domain.model.Company;
import com.nexusflow.iam.domain.model.valueobject.TaxIdentifier;

import java.util.Optional;
import java.util.UUID;

public interface CompanyRepository {

    Company save(Company company);

    Optional<Company> findById(UUID id);

    Optional<Company> findByTaxIdentifier(
            TaxIdentifier taxIdentifier);

    boolean existsByTaxIdentifier(
            TaxIdentifier taxIdentifier);
}