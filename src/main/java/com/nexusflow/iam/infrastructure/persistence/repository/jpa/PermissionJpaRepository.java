package com.nexusflow.iam.infrastructure.persistence.repository.jpa;

import com.nexusflow.iam.infrastructure.persistence.entity.PermissionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PermissionJpaRepository
        extends JpaRepository<PermissionJpaEntity, UUID> {

    Optional<PermissionJpaEntity> findByCode(String code);

    List<PermissionJpaEntity> findAllByIdIn(List<UUID> ids);

    boolean existsByCode(String code);
}