
package com.nexusflow.iam.domain.service;

import com.nexusflow.iam.domain.model.Company;
import com.nexusflow.iam.domain.model.Membership;
import com.nexusflow.iam.domain.model.User;
import com.nexusflow.iam.domain.model.enums.CompanyStatus;

import java.util.Objects;

public class MembershipDomainService {

    public Membership createMembership(
            User user,
            Company company) {
        Objects.requireNonNull(user, "User cannot be null");
        Objects.requireNonNull(company, "Company cannot be null");

        if (!user.canAuthenticate()) {
            throw new IllegalStateException(
                    "Only active users can join a company");
        }

        if (company.getStatus() != CompanyStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Only active companies can accept memberships");
        }

        return Membership.create(
                user.getId(),
                company.getId());
    }
}