
-- Add global user account management permissions.

INSERT INTO iam.permissions (id, code, description)
VALUES
(
    'a1000000-0000-4000-8000-000000000010',
    'IAM.USER_ACTIVATE',
    'Activate user accounts'
),
(
    'a1000000-0000-4000-8000-000000000011',
    'IAM.USER_DEACTIVATE',
    'Deactivate user accounts'
),
(
    'a1000000-0000-4000-8000-000000000012',
    'IAM.USER_BLOCK',
    'Block user accounts'
),
(
    'a1000000-0000-4000-8000-000000000013',
    'IAM.USER_UNBLOCK',
    'Unblock user accounts'
)
ON CONFLICT (code) DO NOTHING;


-- Assign permissions exclusively to SUPER_ADMIN.

INSERT INTO iam.role_permissions (role_id, permission_id)
SELECT
    r.id,
    p.id
FROM iam.roles r
CROSS JOIN iam.permissions p
WHERE r.name = 'SUPER_ADMIN'
  AND p.code IN (
      'IAM.USER_ACTIVATE',
      'IAM.USER_DEACTIVATE',
      'IAM.USER_BLOCK',
      'IAM.USER_UNBLOCK'
  )
ON CONFLICT DO NOTHING;