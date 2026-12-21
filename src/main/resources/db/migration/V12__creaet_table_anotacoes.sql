CREATE TABLE anotacao (
    id            UUID          PRIMARY KEY,
    usuario_id    UUID          NOT NULL,
    texto         VARCHAR(1000) NOT NULL,
    lembrar_em    TIMESTAMPTZ,
    concluida_em  TIMESTAMPTZ,
    criado_em     TIMESTAMPTZ   NOT NULL DEFAULT now(),
    atualizado_em TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT fk_anotacao_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE,
    CONSTRAINT ck_anotacao_texto CHECK (length(btrim(texto)) > 0)
);

CREATE INDEX idx_anotacao_usuario_aberta ON anotacao (usuario_id, concluida_em, lembrar_em);