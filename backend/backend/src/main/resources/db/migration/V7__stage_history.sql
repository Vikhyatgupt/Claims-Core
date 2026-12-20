CREATE TABLE stage_history (
    id          BIGSERIAL PRIMARY KEY,
    company_id  BIGINT      NOT NULL REFERENCES companies (id),
    claim_id    BIGINT      NOT NULL REFERENCES claims (id),
    branch_id   BIGINT      REFERENCES branches (id),
    from_stage  VARCHAR(30),
    to_stage    VARCHAR(30) NOT NULL,
    changed_by  BIGINT      REFERENCES users (id),
    changed_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    reason      VARCHAR(500)
);
CREATE INDEX idx_stage_history_claim ON stage_history (claim_id, changed_at);