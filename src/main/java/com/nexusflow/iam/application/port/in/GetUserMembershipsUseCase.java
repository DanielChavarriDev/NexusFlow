package com.nexusflow.iam.application.port.in;

import com.nexusflow.iam.domain.model.Membership;

import java.util.List;
import java.util.UUID;

public interface GetUserMembershipsUseCase {

    List<Membership> execute(UUID userId);
}