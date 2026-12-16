
package com.nexusflow.iam.infrastructure.persistence.mapper;

import com.nexusflow.iam.domain.model.Role;
import com.nexusflow.iam.infrastructure.persistence.entity.PermissionJpaEntity;
import com.nexusflow.iam.infrastructure.persistence.entity.RoleJpaEntity;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class RolePersistenceMapper {

        public RoleJpaEntity toPersistence(
                        Role role,
                        Set<PermissionJpaEntity> permissions) {

                return new RoleJpaEntity(
                                role.getId(),
                                role.getName(),
                                role.getDescription(),
                                role.getScope(),
                                role.getCompanyId(),
                                permissions);
        }

        public Role toDomain(RoleJpaEntity entity) {

                Set<UUID> permissionIds = entity.getPermissions()
                                .stream()
                                .map(PermissionJpaEntity::getId)
                                .collect(Collectors.toSet());

                return Role.reconstitute(
                                entity.getId(),
                                entity.getName(),
                                entity.getDescription(),
                                entity.getScope(),
                                entity.getCompanyId(),
                                permissionIds);
        }
}