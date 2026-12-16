
package com.nexusflow.iam.domain.repository;

import com.nexusflow.iam.domain.model.Membership;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

// Administrar las relaciones entre usuarios y empresas
public interface MembershipRepository {

    Membership save(Membership membership);

    Optional<Membership> findById(UUID id);

    Optional<Membership> findByUserIdAndCompanyId(
            UUID userId,
            UUID companyId);

    List<Membership> findAllByUserId(UUID userId);

    List<Membership> findAllByCompanyId(UUID companyId);

    boolean existsByUserIdAndCompanyId(
            UUID userId,
            UUID companyId);
}