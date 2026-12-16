-- V6: Hybrid Role Model
-- Platform roles and company-specific roles

-- 1. Add role scope and company ownership.
ALTER TABLE iam.roles
    ADD COLUMN scope VARCHAR(20),
    ADD COLUMN company_id UUID;

-- 2. Preserve existing roles as platform roles.
UPDATE iam.roles
SET scope = 'PLATFORM',
    company_id = NULL;

-- 3. Enforce mandatory role scope.
ALTER TABLE iam.roles
    ALTER COLUMN scope SET NOT NULL;

-- 4. Validate role ownership according to its scope.
ALTER TABLE iam.roles
    ADD CONSTRAINT chk_roles_scope_company
    CHECK (
        (scope = 'PLATFORM' AND company_id IS NULL)
        OR
        (scope = 'COMPANY' AND company_id IS NOT NULL)
    );

-- 5. Establish company referential integrity.
ALTER TABLE iam.roles
    ADD CONSTRAINT fk_roles_company
    FOREIGN KEY (company_id)
    REFERENCES iam.companies(id)
    ON DELETE RESTRICT;

-- 6. Remove the previous global uniqueness constraint
--    on role name, regardless of its generated name.
DO $$
DECLARE
    constraint_record RECORD;
BEGIN
    FOR constraint_record IN
        SELECT c.conname
        FROM pg_constraint c
        JOIN pg_attribute a
            ON a.attrelid = c.conrelid
           AND a.attnum = ANY(c.conkey)
        WHERE c.conrelid = 'iam.roles'::regclass
          AND c.contype = 'u'
        GROUP BY c.conname
        HAVING array_agg(a.attname ORDER BY a.attname)
               = ARRAY['name']::name[]
    LOOP
        EXECUTE format(
            'ALTER TABLE iam.roles DROP CONSTRAINT %I',
            constraint_record.conname
        );
    END LOOP;
END $$;

-- 7. Platform role names must be globally unique.
CREATE UNIQUE INDEX uk_roles_platform_name
    ON iam.roles(name)
    WHERE scope = 'PLATFORM';

-- 8. Company role names must be unique within each company.
CREATE UNIQUE INDEX uk_roles_company_name
    ON iam.roles(company_id, name)
    WHERE scope = 'COMPANY';

-- 9. Optimize company role queries.
CREATE INDEX idx_roles_company_id
    ON iam.roles(company_id)
    WHERE company_id IS NOT NULL;
