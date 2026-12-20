CREATE TABLE user_branches (
    user_id    BIGINT NOT NULL REFERENCES users (id),
    branch_id  BIGINT NOT NULL REFERENCES branches (id),
    PRIMARY KEY (user_id, branch_id)
);