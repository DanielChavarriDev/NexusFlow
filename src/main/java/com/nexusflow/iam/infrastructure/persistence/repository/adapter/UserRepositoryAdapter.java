
package com.nexusflow.iam.infrastructure.persistence.repository.adapter;

import com.nexusflow.iam.domain.model.User;
import com.nexusflow.iam.domain.model.valueobject.Email;
import com.nexusflow.iam.domain.repository.UserRepository;
import com.nexusflow.iam.infrastructure.persistence.mapper.UserPersistenceMapper;
import com.nexusflow.iam.infrastructure.persistence.repository.jpa.UserJpaRepository;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Transactional(readOnly = true)
public class UserRepositoryAdapter implements UserRepository {

    private final UserJpaRepository jpaRepository;
    private final UserPersistenceMapper mapper;

    public UserRepositoryAdapter(
            UserJpaRepository jpaRepository,
            UserPersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public User save(User user) {
        var entity = mapper.toPersistence(user);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<User> findById(UUID id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<User> findByEmail(Email email) {
        return jpaRepository.findByEmail(email.value())
                .map(mapper::toDomain);
    }

    @Override
    public boolean existsByEmail(Email email) {
        return jpaRepository.existsByEmail(email.value());
    }

    @Override
    public List<User> findAllByCompanyId(UUID companyId) {
        return jpaRepository.findAllByCompanyId(companyId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Optional<User> findByIdAndCompanyId(
            UUID userId,
            UUID companyId) {
        return jpaRepository.findByIdAndCompanyId(userId, companyId)
                .map(mapper::toDomain);
    }

    @Override
    public boolean existsByEmailAndIdNot(Email email, UUID userId) {
        return jpaRepository.existsByEmailAndIdNot(
                email.value(),
                userId);
    }
}