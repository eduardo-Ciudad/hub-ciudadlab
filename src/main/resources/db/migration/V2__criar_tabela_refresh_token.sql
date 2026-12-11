CREATE TABLE refresh_token (
    id         UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    usuario_id UUID        NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    expira_em  TIMESTAMPTZ NOT NULL,
    revogado   BOOLEAN     NOT NULL DEFAULT false,
    criado_em  TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT fk_refresh_token_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE,
    CONSTRAINT uk_refresh_token_hash UNIQUE (token_hash)
);

CREATE INDEX idx_refresh_token_usuario ON refresh_token (usuario_id);