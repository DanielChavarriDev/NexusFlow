
package com.nexusflow.iam.infrastructure.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "nexusflow.security.jwt")
public record JwtProperties(
        String secret,
        Duration expiration) {
}