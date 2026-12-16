
-- NEXUSFLOW
-- IAM - Membership Deactivation Permission
-- Migration: V4

-- 1. REGISTER NEW PERMISSION

INSERT INTO iam.permissions (id, code, description)
VALUES (
    'a1000000-0000-4000-8000-000000000009',
    'IAM.MEMBERSHIP_DEACTIVATE',
    'Deactivate company memberships'
)
ON CONFLICT (code) DO NOTHING;


-- 2. ASSIGN PERMISSION TO ADMINISTRATIVE ROLES

INSERT INTO iam.role_permissions (role_id, permission_id)
SELECT
    r.id,
    p.id
FROM iam.roles r
CROSS JOIN iam.permissions p
WHERE r.name IN (
    'SUPER_ADMIN',
    'COMPANY_ADMIN'
)
AND p.code = 'IAM.MEMBERSHIP_DEACTIVATE'
ON CONFLICT DO NOTHING;