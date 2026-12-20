CREATE TABLE app_user (
    id             BIGSERIAL PRIMARY KEY,
    company_id     BIGINT NOT NULL REFERENCES organisation(id),
    role_id        BIGINT NOT NULL REFERENCES role(id),
    username       VARCHAR(100) NOT NULL,
    full_name      VARCHAR(200) NOT NULL,
    password_hash  VARCHAR(255) NOT NULL,
    active         BOOLEAN NOT NULL DEFAULT TRUE,
    created_at     TIMESTAMP NOT NULL DEFAULT now(),
    UNIQUE (company_id, username)
);

CREATE TABLE user_branch (
    user_id    BIGINT NOT NULL REFERENCES app_user(id),
    branch_id  BIGINT NOT NULL REFERENCES branch(id),
    company_id BIGINT NOT NULL REFERENCES organisation(id),
    PRIMARY KEY (user_id, branch_id)
);