
package com.nexusflow.iam.infrastructure.security;

import com.nexusflow.iam.domain.model.enums.CompanyStatus;
import com.nexusflow.iam.domain.model.enums.MembershipStatus;
import com.nexusflow.iam.domain.model.enums.UserStatus;
import com.nexusflow.iam.domain.repository.CompanyRepository;
import com.nexusflow.iam.domain.repository.MembershipRepository;
import com.nexusflow.iam.domain.repository.PermissionRepository;
import com.nexusflow.iam.domain.repository.RoleRepository;
import com.nexusflow.iam.domain.repository.UserRepository;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class JwtAuthorityResolver {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final MembershipRepository membershipRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    public JwtAuthorityResolver(
            UserRepository userRepository,
            CompanyRepository companyRepository,
            MembershipRepository membershipRepository,
            RoleRepository roleRepository,
            PermissionRepository permissionRepository) {

        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.membershipRepository = membershipRepository;
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
    }

    @Transactional(readOnly = true)
    public Optional<List<GrantedAuthority>> resolve(JwtIdentity identity) {

        if (identity == null
                || identity.userId() == null
                || identity.companyId() == null) {
            return Optional.empty();
        }

        var user = userRepository.findById(identity.userId());

        if (user.isEmpty()
                || user.get().getStatus() != UserStatus.ACTIVE) {
            return Optional.empty();
        }

        var company = companyRepository.findById(identity.companyId());

        if (company.isEmpty()
                || company.get().getStatus() != CompanyStatus.ACTIVE) {
            return Optional.empty();
        }

        var membership = membershipRepository.findByUserIdAndCompanyId(
                identity.userId(),
                identity.companyId());

        if (membership.isEmpty()
                || membership.get().getStatus() != MembershipStatus.ACTIVE) {
            return Optional.empty();
        }

        List<UUID> roleIds = List.copyOf(
                membership.get().getRoleIds());

        if (roleIds.isEmpty()) {
            return Optional.of(List.of());
        }

        var roles = roleRepository.findAllByIds(roleIds);

        if (roles.size() != roleIds.stream().distinct().count()) {
            return Optional.empty();
        }

        List<UUID> permissionIds = roles.stream()
                .flatMap(role -> role.getPermissionIds().stream())
                .distinct()
                .toList();

        if (permissionIds.isEmpty()) {
            return Optional.of(List.of());
        }

        var permissions = permissionRepository.findAllByIds(permissionIds);

        if (permissions.size() != permissionIds.size()) {
            return Optional.empty();
        }

        var authorities = new LinkedHashSet<GrantedAuthority>();

        permissions.forEach(permission -> authorities.add(
                new SimpleGrantedAuthority(permission.getCode())));

        return Optional.of(List.copyOf(authorities));
    }
}