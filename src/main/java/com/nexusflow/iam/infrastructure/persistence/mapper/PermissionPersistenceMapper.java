
package com.nexusflow.iam.infrastructure.persistence.mapper;

import com.nexusflow.iam.domain.model.Permission;
import com.nexusflow.iam.infrastructure.persistence.entity.PermissionJpaEntity;

public class PermissionPersistenceMapper {

    public PermissionJpaEntity toPersistence(Permission permission) {
        return new PermissionJpaEntity(
                permission.getId(),
                permission.getCode(),
                permission.getDescription());
    }

    public Permission toDomain(PermissionJpaEntity entity) {
        return Permission.reconstitute(
                entity.getId(),
                entity.getCode(),
                entity.getDescription());
    }
}