package com.nexusflow.iam.interfaces.controller;

import com.nexusflow.iam.application.port.in.RegisterCompanyUseCase;
import com.nexusflow.iam.domain.model.Company;
import com.nexusflow.iam.interfaces.dto.request.RegisterCompanyRequest;
import com.nexusflow.iam.interfaces.dto.response.CompanyResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/iam/companies")
@Tag(name = "Company Management", description = "Company registration and management")
public class CompanyController {

    private final RegisterCompanyUseCase registerCompanyUseCase;

    public CompanyController(
            RegisterCompanyUseCase registerCompanyUseCase) {
        this.registerCompanyUseCase = registerCompanyUseCase;
    }

    @PostMapping
    @Operation(summary = "Register a company", description = "Registers a new company using its business name and tax identifier")
    public ResponseEntity<CompanyResponse> registerCompany(
            @Valid @RequestBody RegisterCompanyRequest request) {

        RegisterCompanyUseCase.Command command = new RegisterCompanyUseCase.Command(
                request.businessName(),
                request.taxIdentifier());

        Company company = registerCompanyUseCase.execute(command);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(CompanyResponse.fromDomain(company));
    }
}