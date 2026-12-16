
-- NEXUSFLOW
-- IAM - Initial Roles and Permissions
-- Migration: V3

-- 1. INITIAL PERMISSIONS

INSERT INTO iam.permissions (id, code, description)
VALUES
    ('a1000000-0000-4000-8000-000000000001', 'IAM.COMPANY_CREATE', 'Register companies'),
    ('a1000000-0000-4000-8000-000000000002', 'IAM.USER_CREATE', 'Register users'),
    ('a1000000-0000-4000-8000-000000000003', 'IAM.USER_READ', 'View users'),
    ('a1000000-0000-4000-8000-000000000004', 'IAM.MEMBERSHIP_CREATE', 'Create company memberships'),
    ('a1000000-0000-4000-8000-000000000005', 'IAM.MEMBERSHIP_READ', 'View company memberships'),
    ('a1000000-0000-4000-8000-000000000006', 'IAM.MEMBERSHIP_ACTIVATE', 'Activate company memberships'),
    ('a1000000-0000-4000-8000-000000000007', 'IAM.ROLE_ASSIGN', 'Assign roles to memberships'),
    ('a1000000-0000-4000-8000-000000000008', 'IAM.ROLE_READ', 'View available roles')
ON CONFLICT (code) DO NOTHING;


-- 2. INITIAL ROLES

INSERT INTO iam.roles (id, name, description)
VALUES
    ('b1000000-0000-4000-8000-000000000001', 'SUPER_ADMIN', 'Global platform administrator'),
    ('b1000000-0000-4000-8000-000000000002', 'COMPANY_ADMIN', 'Company administrator'),
    ('b1000000-0000-4000-8000-000000000003', 'COMPANY_MEMBER', 'Standard company member')
ON CONFLICT (name) DO NOTHING;


-- 3. SUPER_ADMIN PERMISSIONS

INSERT INTO iam.role_permissions (role_id, permission_id)
SELECT
    'b1000000-0000-4000-8000-000000000001',
    p.id
FROM iam.permissions p
WHERE p.code IN (
    'IAM.COMPANY_CREATE',
    'IAM.USER_CREATE',
    'IAM.USER_READ',
    'IAM.MEMBERSHIP_CREATE',
    'IAM.MEMBERSHIP_READ',
    'IAM.MEMBERSHIP_ACTIVATE',
    'IAM.ROLE_ASSIGN',
    'IAM.ROLE_READ'
)
ON CONFLICT DO NOTHING;


-- 4. COMPANY_ADMIN PERMISSIONS

INSERT INTO iam.role_permissions (role_id, permission_id)
SELECT
    'b1000000-0000-4000-8000-000000000002',
    p.id
FROM iam.permissions p
WHERE p.code IN (
    'IAM.USER_CREATE',
    'IAM.USER_READ',
    'IAM.MEMBERSHIP_CREATE',
    'IAM.MEMBERSHIP_READ',
    'IAM.MEMBERSHIP_ACTIVATE',
    'IAM.ROLE_READ'
)
ON CONFLICT DO NOTHING;


-- 5. COMPANY_MEMBER

-- Standard members receive no administrative permissions initially.