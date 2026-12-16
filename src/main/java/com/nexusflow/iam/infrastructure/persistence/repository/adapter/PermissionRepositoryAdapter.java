
package com.nexusflow.iam.infrastructure.persistence.repository.adapter;

import com.nexusflow.iam.domain.model.Permission;
import com.nexusflow.iam.domain.repository.PermissionRepository;
import com.nexusflow.iam.infrastructure.persistence.mapper.PermissionPersistenceMapper;
import com.nexusflow.iam.infrastructure.persistence.repository.jpa.PermissionJpaRepository;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Transactional(readOnly = true)
public class PermissionRepositoryAdapter implements PermissionRepository {

    private final PermissionJpaRepository jpaRepository;
    private final PermissionPersistenceMapper mapper;

    public PermissionRepositoryAdapter(
            PermissionJpaRepository jpaRepository,
            PermissionPersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public Permission save(Permission permission) {
        var entity = mapper.toPersistence(permission);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<Permission> findById(UUID id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Permission> findByCode(String code) {
        return jpaRepository.findByCode(code).map(mapper::toDomain);
    }

    @Override
    public List<Permission> findAll() {
        return jpaRepository.findAll()
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Permission> findAllByIds(List<UUID> ids) {

        if (ids == null || ids.isEmpty()) {
            return List.of();
        }

        List<UUID> uniqueIds = ids.stream()
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();

        if (uniqueIds.isEmpty()) {
            return List.of();
        }

        return jpaRepository.findAllByIdIn(uniqueIds)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsByCode(String code) {
        return jpaRepository.existsByCode(code);
    }
}