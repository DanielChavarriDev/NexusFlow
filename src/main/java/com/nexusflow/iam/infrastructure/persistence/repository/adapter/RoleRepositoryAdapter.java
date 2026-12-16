
package com.nexusflow.iam.infrastructure.persistence.repository.adapter;

import com.nexusflow.iam.domain.model.Role;
import com.nexusflow.iam.domain.model.enums.RoleScope;
import com.nexusflow.iam.domain.repository.RoleRepository;
import com.nexusflow.iam.infrastructure.persistence.mapper.RolePersistenceMapper;
import com.nexusflow.iam.infrastructure.persistence.repository.jpa.PermissionJpaRepository;
import com.nexusflow.iam.infrastructure.persistence.repository.jpa.RoleJpaRepository;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
@Transactional(readOnly = true)
public class RoleRepositoryAdapter implements RoleRepository {

    private final RoleJpaRepository jpaRepository;
    private final PermissionJpaRepository permissionJpaRepository;
    private final RolePersistenceMapper mapper;

    public RoleRepositoryAdapter(
            RoleJpaRepository jpaRepository,
            PermissionJpaRepository permissionJpaRepository,
            RolePersistenceMapper mapper) {

        this.jpaRepository = Objects.requireNonNull(jpaRepository);
        this.permissionJpaRepository = Objects.requireNonNull(permissionJpaRepository);
        this.mapper = Objects.requireNonNull(mapper);
    }

    @Override
    @Transactional
    public Role save(Role role) {

        Objects.requireNonNull(role, "Role cannot be null");

        var permissions = role.getPermissionIds().stream()
                .map(permissionJpaRepository::getReferenceById)
                .collect(Collectors.toSet());

        var entity = mapper.toPersistence(role, permissions);

        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<Role> findById(UUID id) {
        return jpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    // PLATFORM

    @Override
    public List<Role> findAllPlatformRoles() {

        return jpaRepository.findAllByScope(RoleScope.PLATFORM)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Role> findPlatformRoleByName(String name) {

        return jpaRepository
                .findByNameAndScopeAndCompanyIdIsNull(
                        name.trim().toUpperCase(),
                        RoleScope.PLATFORM)
                .map(mapper::toDomain);
    }

    @Override
    public boolean existsPlatformRoleByName(String name) {

        return jpaRepository.existsByNameAndScopeAndCompanyIdIsNull(
                name.trim().toUpperCase(),
                RoleScope.PLATFORM);
    }

    // COMPANY

    @Override
    public List<Role> findAllByCompanyId(UUID companyId) {

        Objects.requireNonNull(companyId, "Company ID cannot be null");

        return jpaRepository.findAllByScopeAndCompanyId(
                RoleScope.COMPANY,
                companyId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Role> findCompanyRoleByName(
            String name,
            UUID companyId) {

        Objects.requireNonNull(companyId, "Company ID cannot be null");

        return jpaRepository.findByNameAndScopeAndCompanyId(
                name.trim().toUpperCase(),
                RoleScope.COMPANY,
                companyId)
                .map(mapper::toDomain);
    }

    @Override
    public boolean existsCompanyRoleByName(
            String name,
            UUID companyId) {

        Objects.requireNonNull(companyId, "Company ID cannot be null");

        return jpaRepository.existsByNameAndScopeAndCompanyId(
                name.trim().toUpperCase(),
                RoleScope.COMPANY,
                companyId);
    }

    // MEMBERSHIP / JWT

    @Override
    public List<Role> findAllByIds(List<UUID> ids) {

        if (ids == null || ids.isEmpty()) {
            return List.of();
        }

        List<UUID> uniqueIds = ids.stream()
                .filter(Objects::nonNull)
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

    // COMPATIBILIDAD TEMPORAL: únicamente roles PLATFORM.

    @Override
    public Optional<Role> findByName(String name) {
        return findPlatformRoleByName(name);
    }

    @Override
    public List<Role> findAll() {
        return findAllPlatformRoles();
    }

    @Override
    public boolean existsByName(String name) {
        return existsPlatformRoleByName(name);
    }
}