
package com.nexusflow.iam.domain.repository;

import com.nexusflow.iam.domain.model.User;
import com.nexusflow.iam.domain.model.valueobject.Email;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository {

    User save(User user);

    Optional<User> findById(UUID id);

    Optional<User> findByEmail(Email email);

    boolean existsByEmail(Email email);

    List<User> findAllByCompanyId(UUID companyId);

    Optional<User> findByIdAndCompanyId(UUID userId, UUID companyId);

    boolean existsByEmailAndIdNot(Email email, UUID userId);
}