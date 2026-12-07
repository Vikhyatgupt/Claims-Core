-- Organisation model (R1, R2), users with roles, and the claims table (empty for now).
CREATE TABLE companies (
    id          BIGSERIAL PRIMARY KEY,
    code        VARCHAR(20)  NOT NULL UNIQUE,
    name        VARCHAR(200) NOT NULL,
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE branches (
    id          BIGSERIAL PRIMARY KEY,
    company_id  BIGINT       NOT NULL REFERENCES companies (id),
    code        VARCHAR(20)  NOT NULL,
    name        VARCHAR(200) NOT NULL,
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    UNIQUE (company_id, code)
);

CREATE TABLE users (
    id             BIGSERIAL PRIMARY KEY,
    company_id     BIGINT       NOT NULL REFERENCES companies (id),
    username       VARCHAR(100) NOT NULL,
    password_hash  VARCHAR(100) NOT NULL,
    full_name      VARCHAR(200) NOT NULL,
    role           VARCHAR(30)  NOT NULL,
    active         BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT chk_users_role CHECK (role IN (
        'ADMINISTRATOR', 'DESK_EXECUTIVE', 'MEDICAL_OFFICER',
        'SENIOR_MEDICAL_OFFICER', 'INSURER_VIEWER', 'ACCOUNTS'))
);
CREATE UNIQUE INDEX uq_users_username ON users (lower(username));

-- Branches a user works for (R2)
CREATE TABLE user_branches (
    user_id    BIGINT NOT NULL REFERENCES users (id),
    branch_id  BIGINT NOT NULL REFERENCES branches (id),
    PRIMARY KEY (user_id, branch_id)
);

-- Every claim belongs to one company; all reads filter on company_id (A.2).
CREATE TABLE claims (
    id            BIGSERIAL PRIMARY KEY,
    company_id    BIGINT      NOT NULL REFERENCES companies (id),
    branch_id     BIGINT      NOT NULL REFERENCES branches (id),
    claim_number  VARCHAR(40) NOT NULL,
    stage         VARCHAR(30) NOT NULL DEFAULT 'REGISTERED',
    created_by    BIGINT REFERENCES users (id),
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (branch_id, claim_number)
);
CREATE INDEX idx_claims_company_created ON claims (company_id, created_at DESC);