
package com.nexusflow.iam.domain.repository;

import com.nexusflow.iam.domain.model.Permission;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PermissionRepository {

    Permission save(Permission permission);

    Optional<Permission> findById(UUID id);

    Optional<Permission> findByCode(String code);

    List<Permission> findAll();

    List<Permission> findAllByIds(List<UUID> ids);

    boolean existsByCode(String code);
}