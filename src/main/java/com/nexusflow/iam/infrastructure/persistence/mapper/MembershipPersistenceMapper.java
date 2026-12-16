
package com.nexusflow.iam.infrastructure.persistence.mapper;

import com.nexusflow.iam.domain.model.Membership;
import com.nexusflow.iam.infrastructure.persistence.entity.CompanyJpaEntity;
import com.nexusflow.iam.infrastructure.persistence.entity.MembershipJpaEntity;
import com.nexusflow.iam.infrastructure.persistence.entity.RoleJpaEntity;
import com.nexusflow.iam.infrastructure.persistence.entity.UserJpaEntity;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class MembershipPersistenceMapper {

    public MembershipJpaEntity toPersistence(
            Membership membership,
            UserJpaEntity user,
            CompanyJpaEntity company,
            Set<RoleJpaEntity> roles) {
        return new MembershipJpaEntity(
                membership.getId(),
                user,
                company,
                roles,
                membership.getStatus(),
                membership.getCreatedAt());
    }

    public Membership toDomain(MembershipJpaEntity entity) {

        Set<UUID> roleIds = entity.getRoles()
                .stream()
                .map(RoleJpaEntity::getId)
                .collect(Collectors.toSet());

        return Membership.reconstitute(
                entity.getId(),
                entity.getUser().getId(),
                entity.getCompany().getId(),
                roleIds,
                entity.getStatus(),
                entity.getCreatedAt());
    }
}