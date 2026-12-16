
// Coordinar el registro de empresas y evitar duplicados por identificador tributario

package com.nexusflow.iam.application.service;

import com.nexusflow.iam.application.exception.CompanyAlreadyExistsException;
import com.nexusflow.iam.application.port.in.RegisterCompanyUseCase;
import com.nexusflow.iam.domain.model.Company;
import com.nexusflow.iam.domain.model.valueobject.TaxIdentifier;
import com.nexusflow.iam.domain.repository.CompanyRepository;

import java.util.Objects;

public class RegisterCompanyService implements RegisterCompanyUseCase {

    private final CompanyRepository companyRepository;

    public RegisterCompanyService(CompanyRepository companyRepository) {
        this.companyRepository = Objects.requireNonNull(companyRepository);
    }

    @Override
    public Company execute(Command command) {
        Objects.requireNonNull(command, "Command cannot be null");

        TaxIdentifier taxIdentifier = new TaxIdentifier(command.taxIdentifier());

        if (companyRepository.existsByTaxIdentifier(taxIdentifier)) {
            throw new CompanyAlreadyExistsException();
        }

        Company company = Company.create(
                command.businessName(),
                taxIdentifier);

        return companyRepository.save(company);
    }
}