CREATE TABLE transacao (
    id         UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    usuario_id UUID          NOT NULL,
    tipo       VARCHAR(10)   NOT NULL,
    valor      NUMERIC(12,2) NOT NULL,
    descricao  VARCHAR(120)  NOT NULL,
    data       DATE          NOT NULL,
    criado_em  TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT fk_transacao_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE,
    CONSTRAINT ck_transacao_tipo CHECK (tipo IN ('ENTRADA', 'SAIDA')),
    CONSTRAINT ck_transacao_valor_positivo CHECK (valor > 0)
);

CREATE INDEX idx_transacao_usuario_data ON transacao (usuario_id, data DESC);