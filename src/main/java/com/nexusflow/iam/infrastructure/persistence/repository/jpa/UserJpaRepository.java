
package com.nexusflow.iam.infrastructure.persistence.repository.jpa;

import com.nexusflow.iam.infrastructure.persistence.entity.UserJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserJpaRepository
        extends JpaRepository<UserJpaEntity, UUID> {

    Optional<UserJpaEntity> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, UUID id);

    @Query("""
            SELECT DISTINCT u
            FROM MembershipJpaEntity m
            JOIN m.user u
            WHERE m.company.id = :companyId
            ORDER BY u.createdAt DESC
            """)
    List<UserJpaEntity> findAllByCompanyId(
            @Param("companyId") UUID companyId);

    @Query("""
            SELECT DISTINCT u
            FROM MembershipJpaEntity m
            JOIN m.user u
            WHERE u.id = :userId
              AND m.company.id = :companyId
            """)
    Optional<UserJpaEntity> findByIdAndCompanyId(
            @Param("userId") UUID userId,
            @Param("companyId") UUID companyId);
}