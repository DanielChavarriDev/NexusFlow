
package com.nexusflow.iam.infrastructure.persistence.entity;

import com.nexusflow.iam.domain.model.enums.MembershipStatus;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "memberships", schema = "iam", uniqueConstraints = {
        @UniqueConstraint(name = "uk_memberships_user_company", columnNames = { "user_id", "company_id" })
})
public class MembershipJpaEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserJpaEntity user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private CompanyJpaEntity company;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "membership_roles", schema = "iam", joinColumns = @JoinColumn(name = "membership_id"), inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<RoleJpaEntity> roles = new HashSet<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MembershipStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected MembershipJpaEntity() {
    }

    public MembershipJpaEntity(
            UUID id,
            UserJpaEntity user,
            CompanyJpaEntity company,
            Set<RoleJpaEntity> roles,
            MembershipStatus status,
            Instant createdAt) {
        this.id = id;
        this.user = user;
        this.company = company;
        this.roles = new HashSet<>(roles);
        this.status = status;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public UserJpaEntity getUser() {
        return user;
    }

    public CompanyJpaEntity getCompany() {
        return company;
    }

    public Set<RoleJpaEntity> getRoles() {
        return roles;
    }

    public MembershipStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}