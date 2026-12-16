
package com.nexusflow.iam.infrastructure.persistence.repository.jpa;

import com.nexusflow.iam.infrastructure.persistence.entity.MembershipJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MembershipJpaRepository
        extends JpaRepository<MembershipJpaEntity, UUID> {

    List<MembershipJpaEntity> findAllByUser_Id(UUID userId);

    List<MembershipJpaEntity> findAllByCompany_Id(UUID companyId);

    Optional<MembershipJpaEntity> findByUser_IdAndCompany_Id(
            UUID userId,
            UUID companyId);

    boolean existsByUser_IdAndCompany_Id(
            UUID userId,
            UUID companyId);
}