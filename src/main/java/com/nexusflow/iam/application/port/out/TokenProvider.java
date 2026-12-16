
package com.nexusflow.iam.application.port.out;

import java.time.Duration;
import java.util.UUID;

public interface TokenProvider {

    String generateAccessToken(UUID userId, UUID companyId);

    boolean isTokenValid(String token);

    Duration getExpiration();
}