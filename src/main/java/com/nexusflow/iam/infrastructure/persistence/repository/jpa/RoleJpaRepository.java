
package com.nexusflow.iam.infrastructure.persistence.repository.jpa;

import com.nexusflow.iam.domain.model.enums.RoleScope;
import com.nexusflow.iam.infrastructure.persistence.entity.RoleJpaEntity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RoleJpaRepository
        extends JpaRepository<RoleJpaEntity, UUID> {

    // Consultas generales por alcance.
    List<RoleJpaEntity> findAllByScope(RoleScope scope);

    // Consultas de roles pertenecientes a una empresa.
    List<RoleJpaEntity> findAllByScopeAndCompanyId(
            RoleScope scope,
            UUID companyId);

    // Búsqueda de roles empresariales por nombre.
    Optional<RoleJpaEntity> findByNameAndScopeAndCompanyId(
            String name,
            RoleScope scope,
            UUID companyId);

    // Búsqueda de roles globales por nombre.
    Optional<RoleJpaEntity> findByNameAndScopeAndCompanyIdIsNull(
            String name,
            RoleScope scope);

    // Validación de nombres duplicados en una empresa.
    boolean existsByNameAndScopeAndCompanyId(
            String name,
            RoleScope scope,
            UUID companyId);

    // Validación de nombres duplicados en la plataforma.
    boolean existsByNameAndScopeAndCompanyIdIsNull(
            String name,
            RoleScope scope);

    // Búsqueda por identificadores.
    List<RoleJpaEntity> findAllByIdIn(List<UUID> ids);
}