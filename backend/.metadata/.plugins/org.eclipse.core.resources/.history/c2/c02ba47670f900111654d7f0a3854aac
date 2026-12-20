CREATE TABLE stage_history (
    id          BIGSERIAL PRIMARY KEY,
    company_id  BIGINT NOT NULL REFERENCES organisation(id),
    claim_id    BIGINT NOT NULL REFERENCES claim(id),
    branch_id   BIGINT REFERENCES branch(id),
    from_stage  VARCHAR(40),
    to_stage    VARCHAR(40) NOT NULL,
    changed_by  BIGINT REFERENCES app_user(id),
    changed_at  TIMESTAMP NOT NULL DEFAULT now(),
    reason      VARCHAR(500)
);
