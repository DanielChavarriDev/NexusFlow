
package com.nexusflow.iam.application.port.out;

import java.util.Optional;
import java.util.UUID;

public interface CurrentUserProvider {

    Optional<CurrentUser> getCurrentUser();

    record CurrentUser(
            UUID userId,
            UUID companyId) {
    }
}