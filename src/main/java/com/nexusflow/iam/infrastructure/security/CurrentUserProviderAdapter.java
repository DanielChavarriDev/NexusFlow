
package com.nexusflow.iam.infrastructure.security;

import com.nexusflow.iam.application.port.out.CurrentUserProvider;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class CurrentUserProviderAdapter implements CurrentUserProvider {

    @Override
    public Optional<CurrentUser> getCurrentUser() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof JwtIdentity identity)) {
            return Optional.empty();
        }

        return Optional.of(
                new CurrentUser(
                        identity.userId(),
                        identity.companyId()));
    }
}