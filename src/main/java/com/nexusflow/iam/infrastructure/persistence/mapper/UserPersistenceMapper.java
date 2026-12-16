
package com.nexusflow.iam.infrastructure.persistence.mapper;

import com.nexusflow.iam.domain.model.User;
import com.nexusflow.iam.domain.model.valueobject.Email;
import com.nexusflow.iam.domain.model.valueobject.FullName;
import com.nexusflow.iam.domain.model.valueobject.PasswordHash;
import com.nexusflow.iam.infrastructure.persistence.entity.UserJpaEntity;

public class UserPersistenceMapper {

    public UserJpaEntity toPersistence(User user) {
        return new UserJpaEntity(
                user.getId(),
                user.getFullName().value(),
                user.getEmail().value(),
                user.getPasswordHash().value(),
                user.getStatus(),
                user.getCreatedAt());
    }

    public User toDomain(UserJpaEntity entity) {
        return User.reconstitute(
                entity.getId(),
                new FullName(entity.getFullName()),
                new Email(entity.getEmail()),
                new PasswordHash(entity.getPasswordHash()),
                entity.getStatus(),
                entity.getCreatedAt());
    }
}