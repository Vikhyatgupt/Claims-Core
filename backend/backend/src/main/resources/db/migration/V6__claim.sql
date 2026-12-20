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