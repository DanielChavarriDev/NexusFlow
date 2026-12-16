package com.nexusflow.iam.application.port.in;

import com.nexusflow.iam.domain.model.Membership;

import java.util.List;

public interface GetCompanyMembershipsUseCase {

    List<Membership> execute();
}