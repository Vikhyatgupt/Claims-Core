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