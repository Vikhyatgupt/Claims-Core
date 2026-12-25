ALTER TABLE claim ADD COLUMN claim_type VARCHAR(40) NOT NULL DEFAULT 'CASHLESS';

CREATE TABLE required_document (
    id             BIGSERIAL PRIMARY KEY,
    company_id     BIGINT NOT NULL REFERENCES organisation(id),
    claim_type     VARCHAR(40) NOT NULL,
    document_type  VARCHAR(60) NOT NULL,
    UNIQUE (company_id, claim_type, document_type)
);

CREATE TABLE claim_document (
    id             BIGSERIAL PRIMARY KEY,
    company_id     BIGINT NOT NULL REFERENCES organisation(id),
    claim_id       BIGINT NOT NULL REFERENCES claim(id),
    document_type  VARCHAR(60) NOT NULL,
    file_name      VARCHAR(255) NOT NULL,
    content_type   VARCHAR(100) NOT NULL,
    size_bytes     BIGINT NOT NULL,
    storage_path   VARCHAR(500) NOT NULL,
    uploaded_by    BIGINT REFERENCES app_user(id),
    uploaded_at    TIMESTAMP NOT NULL DEFAULT now()
);