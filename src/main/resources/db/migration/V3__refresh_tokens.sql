CREATE TABLE refresh_tokens (
                                id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                user_id        BIGINT      NOT NULL,
                                token_hash     VARCHAR(64) NOT NULL,
                                expires_at     TIMESTAMPTZ NOT NULL,
                                created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
                                revoked_at     TIMESTAMPTZ,
                                replaced_by_id BIGINT,
                                CONSTRAINT uk_refresh_tokens_hash UNIQUE (token_hash),
                                CONSTRAINT fk_refresh_tokens_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
                                CONSTRAINT fk_refresh_tokens_replaced_by FOREIGN KEY (replaced_by_id) REFERENCES refresh_tokens (id)
);

CREATE INDEX ix_refresh_tokens_user_id ON refresh_tokens (user_id);

ALTER TABLE users DROP CONSTRAINT ck_users_role;
ALTER TABLE users ADD CONSTRAINT ck_users_role
    CHECK (role IN ('ADMIN', 'MANAGER', 'SALES', 'USER'));