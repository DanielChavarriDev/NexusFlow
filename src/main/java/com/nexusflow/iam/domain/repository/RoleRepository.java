package com.nexusflow.iam.domain.repository;

import com.nexusflow.iam.domain.model.Role;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RoleRepository {

    Role save(Role role);

    Optional<Role> findById(UUID id);

    // Roles globales de plataforma
    List<Role> findAllPlatformRoles();

    Optional<Role> findPlatformRoleByName(String name);

    boolean existsPlatformRoleByName(String name);

    // Roles personalizados de una empresa
    List<Role> findAllByCompanyId(UUID companyId);

    Optional<Role> findCompanyRoleByName(String name, UUID companyId);

    boolean existsCompanyRoleByName(String name, UUID companyId);

    // Consulta por IDs para resolver los roles de una membresía
    List<Role> findAllByIds(List<UUID> ids);

    Optional<Role> findByName(String name);

    List<Role> findAll();

    boolean existsByName(String name);
}