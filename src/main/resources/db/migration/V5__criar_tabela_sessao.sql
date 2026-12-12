CREATE TABLE sessao (
    id                UUID         PRIMARY KEY,
    usuario_id        UUID         NOT NULL,
    compromisso_id    UUID,
    tipo              VARCHAR(20)  NOT NULL,
    titulo            VARCHAR(100),
    inicio            TIMESTAMPTZ  NOT NULL,
    fim               TIMESTAMPTZ  NOT NULL,
    duracao_segundos  INTEGER      NOT NULL,
    distancia_km      NUMERIC(6,2),
    observacao        VARCHAR(500),
    criado_em         TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT fk_sessao_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE,
    CONSTRAINT fk_sessao_compromisso FOREIGN KEY (compromisso_id) REFERENCES compromisso (id) ON DELETE SET NULL,
    CONSTRAINT ck_sessao_tipo CHECK (tipo IN ('CORRIDA', 'ACADEMIA', 'OUTRO_TREINO', 'ESTUDO')),
    CONSTRAINT ck_sessao_periodo CHECK (fim > inicio),
    CONSTRAINT ck_sessao_duracao CHECK (duracao_segundos > 0),
    CONSTRAINT ck_sessao_distancia CHECK (distancia_km IS NULL OR distancia_km > 0)
);

CREATE INDEX idx_sessao_usuario_inicio ON sessao (usuario_id, inicio DESC);