
package com.nexusflow.iam.infrastructure.persistence.repository.adapter;

import com.nexusflow.iam.domain.model.Membership;
import com.nexusflow.iam.domain.repository.MembershipRepository;
import com.nexusflow.iam.infrastructure.persistence.mapper.MembershipPersistenceMapper;
import com.nexusflow.iam.infrastructure.persistence.repository.jpa.MembershipJpaRepository;
import com.nexusflow.iam.infrastructure.persistence.repository.jpa.RoleJpaRepository;
import com.nexusflow.iam.infrastructure.persistence.repository.jpa.UserJpaRepository;
import com.nexusflow.iam.infrastructure.persistence.repository.jpa.CompanyJpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
@Transactional(readOnly = true)
public class MembershipRepositoryAdapter implements MembershipRepository {

    private final MembershipJpaRepository jpaRepository;
    private final UserJpaRepository userJpaRepository;
    private final CompanyJpaRepository companyJpaRepository;
    private final RoleJpaRepository roleJpaRepository;
    private final MembershipPersistenceMapper mapper;

    public MembershipRepositoryAdapter(
            MembershipJpaRepository jpaRepository,
            UserJpaRepository userJpaRepository,
            CompanyJpaRepository companyJpaRepository,
            RoleJpaRepository roleJpaRepository,
            MembershipPersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.userJpaRepository = userJpaRepository;
        this.companyJpaRepository = companyJpaRepository;
        this.roleJpaRepository = roleJpaRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public Membership save(Membership membership) {
        var user = userJpaRepository.getReferenceById(membership.getUserId());
        var company = companyJpaRepository.getReferenceById(membership.getCompanyId());

        var roles = membership.getRoleIds().stream()
                .map(roleJpaRepository::getReferenceById)
                .collect(Collectors.toSet());

        var entity = mapper.toPersistence(membership, user, company, roles);

        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<Membership> findById(UUID id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Membership> findAllByUserId(UUID userId) {
        return jpaRepository.findAllByUser_Id(userId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Membership> findAllByCompanyId(UUID companyId) {
        return jpaRepository.findAllByCompany_Id(companyId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsByUserIdAndCompanyId(UUID userId, UUID companyId) {
        return jpaRepository.existsByUser_IdAndCompany_Id(userId, companyId);
    }

    @Override
    public Optional<Membership> findByUserIdAndCompanyId(
            UUID userId,
            UUID companyId) {

        return jpaRepository
                .findByUser_IdAndCompany_Id(userId, companyId)
                .map(mapper::toDomain);
    }
}
