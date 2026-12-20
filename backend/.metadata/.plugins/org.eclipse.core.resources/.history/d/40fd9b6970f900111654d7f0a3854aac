CREATE TABLE claim (
    id              BIGSERIAL PRIMARY KEY,
    company_id      BIGINT NOT NULL REFERENCES organisation(id),
    branch_id       BIGINT NOT NULL REFERENCES branch(id),
    claim_number    VARCHAR(50) NOT NULL,
    financial_year  VARCHAR(9) NOT NULL,
    member_id       BIGINT,
    hospital_name   VARCHAR(200),
    admission_date  DATE,
    stage           VARCHAR(40) NOT NULL DEFAULT 'REGISTERED',
    registered_at   TIMESTAMP NOT NULL DEFAULT now(),
    created_by      BIGINT REFERENCES app_user(id),
    UNIQUE (company_id, branch_id, financial_year, claim_number)
);