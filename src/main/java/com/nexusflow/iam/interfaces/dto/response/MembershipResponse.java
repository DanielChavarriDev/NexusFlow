
package com.nexusflow.iam.interfaces.dto.response;

import com.nexusflow.iam.domain.model.Membership;
import com.nexusflow.iam.domain.model.enums.MembershipStatus;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record MembershipResponse(
        UUID id,
        UUID userId,
        UUID companyId,
        Set<UUID> roleIds,
        MembershipStatus status,
        Instant createdAt) {

    public static MembershipResponse fromDomain(Membership membership) {
        return new MembershipResponse(
                membership.getId(),
                membership.getUserId(),
                membership.getCompanyId(),
                membership.getRoleIds(),
                membership.getStatus(),
                membership.getCreatedAt());
    }
}