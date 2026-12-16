
package com.nexusflow.iam.infrastructure.persistence.entity;

import com.nexusflow.iam.domain.model.enums.RoleScope;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "roles", schema = "iam")
public class RoleJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(nullable = false, length = 200)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RoleScope scope;

    @Column(name = "company_id")
    private UUID companyId;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "role_permissions", schema = "iam", joinColumns = @JoinColumn(name = "role_id"), inverseJoinColumns = @JoinColumn(name = "permission_id"))
    private Set<PermissionJpaEntity> permissions = new HashSet<>();

    protected RoleJpaEntity() {
    }

    public RoleJpaEntity(
            UUID id,
            String name,
            String description,
            RoleScope scope,
            UUID companyId,
            Set<PermissionJpaEntity> permissions) {

        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
        this.description = Objects.requireNonNull(description);
        this.scope = Objects.requireNonNull(scope);
        this.companyId = companyId;
        this.permissions = new HashSet<>(
                Objects.requireNonNull(permissions));

        validateCompanyOwnership();
    }

    private void validateCompanyOwnership() {

        if (scope == RoleScope.PLATFORM && companyId != null) {
            throw new IllegalArgumentException(
                    "Platform roles cannot belong to a company");
        }

        if (scope == RoleScope.COMPANY && companyId == null) {
            throw new IllegalArgumentException(
                    "Company roles must belong to a company");
        }
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public RoleScope getScope() {
        return scope;
    }

    public UUID getCompanyId() {
        return companyId;
    }

    public Set<PermissionJpaEntity> getPermissions() {
        return permissions;
    }
}