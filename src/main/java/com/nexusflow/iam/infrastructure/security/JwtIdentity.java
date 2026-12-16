package com.nexusflow.iam.infrastructure.security;

import java.util.UUID;

public record JwtIdentity(
        UUID userId,
        UUID companyId) {
}