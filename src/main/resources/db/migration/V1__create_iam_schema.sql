
-- NEXUSFLOW
-- IAM - Initial Database Schema
-- Migration: V1

CREATE SCHEMA IF NOT EXISTS iam;

-- 1. COMPANIES

CREATE TABLE iam.companies (
    id UUID PRIMARY KEY,
    business_name VARCHAR(150) NOT NULL,
    tax_identifier VARCHAR(11) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,

    CONSTRAINT uk_companies_tax_identifier
        UNIQUE (tax_identifier),

    CONSTRAINT ck_companies_status
        CHECK (status IN ('ACTIVE', 'INACTIVE', 'SUSPENDED'))
);

-- 2. USERS

CREATE TABLE iam.users (
    id UUID PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(254) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,

    CONSTRAINT uk_users_email
        UNIQUE (email),

    CONSTRAINT ck_users_status
        CHECK (status IN ('ACTIVE', 'INACTIVE', 'BLOCKED'))
);

-- 3. ROLES

CREATE TABLE iam.roles (
    id UUID PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    description VARCHAR(200) NOT NULL,

    CONSTRAINT uk_roles_name
        UNIQUE (name)
);

-- 4. PERMISSIONS

CREATE TABLE iam.permissions (
    id UUID PRIMARY KEY,
    code VARCHAR(100) NOT NULL,
    description VARCHAR(200) NOT NULL,

    CONSTRAINT uk_permissions_code
        UNIQUE (code)
);

-- 5. MEMBERSHIPS

CREATE TABLE iam.memberships (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    company_id UUID NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,

    CONSTRAINT fk_memberships_user
        FOREIGN KEY (user_id)
        REFERENCES iam.users(id),

    CONSTRAINT fk_memberships_company
        FOREIGN KEY (company_id)
        REFERENCES iam.companies(id),

    CONSTRAINT uk_memberships_user_company
        UNIQUE (user_id, company_id),

    CONSTRAINT ck_memberships_status
        CHECK (status IN ('ACTIVE', 'INACTIVE', 'PENDING'))
);

-- 6. MEMBERSHIP ROLES

CREATE TABLE iam.membership_roles (
    membership_id UUID NOT NULL,
    role_id UUID NOT NULL,

    PRIMARY KEY (membership_id, role_id),

    CONSTRAINT fk_membership_roles_membership
        FOREIGN KEY (membership_id)
        REFERENCES iam.memberships(id),

    CONSTRAINT fk_membership_roles_role
        FOREIGN KEY (role_id)
        REFERENCES iam.roles(id)
);

-- 7. ROLE PERMISSIONS

CREATE TABLE iam.role_permissions (
    role_id UUID NOT NULL,
    permission_id UUID NOT NULL,

    PRIMARY KEY (role_id, permission_id),

    CONSTRAINT fk_role_permissions_role
        FOREIGN KEY (role_id)
        REFERENCES iam.roles(id),

    CONSTRAINT fk_role_permissions_permission
        FOREIGN KEY (permission_id)
        REFERENCES iam.permissions(id)
);

-- 8. INDEXES

CREATE INDEX idx_memberships_user_id
    ON iam.memberships(user_id);

CREATE INDEX idx_memberships_company_id
    ON iam.memberships(company_id);

CREATE INDEX idx_membership_roles_role_id
    ON iam.membership_roles(role_id);

CREATE INDEX idx_role_permissions_permission_id
    ON iam.role_permissions(permission_id);