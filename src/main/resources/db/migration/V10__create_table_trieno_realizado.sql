CREATE TABLE treino_realizado (
    sessao_id     UUID         PRIMARY KEY,
    usuario_id    UUID         NOT NULL,
    ficha_id      UUID,
    ficha_letra   VARCHAR(1),
    ficha_titulo  VARCHAR(60),
    criado_em     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT fk_treino_realizado_sessao FOREIGN KEY (sessao_id) REFERENCES sessao (id) ON DELETE CASCADE,
    CONSTRAINT fk_treino_realizado_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE,
    CONSTRAINT fk_treino_realizado_ficha FOREIGN KEY (ficha_id) REFERENCES ficha_treino (id)
);

CREATE INDEX ix_treino_realizado_ficha ON treino_realizado (ficha_id);

CREATE TABLE serie_realizada (
    id               UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    sessao_id        UUID          NOT NULL,
    exercicio_id     UUID          NOT NULL,
    ordem_exercicio  SMALLINT      NOT NULL,
    numero           SMALLINT      NOT NULL,
    repeticoes       SMALLINT      NOT NULL,
    carga_kg         NUMERIC(6,2),
    CONSTRAINT fk_serie_realizada_treino FOREIGN KEY (sessao_id) REFERENCES treino_realizado (sessao_id) ON DELETE CASCADE,
    CONSTRAINT fk_serie_realizada_exercicio FOREIGN KEY (exercicio_id) REFERENCES exercicio (id),
    CONSTRAINT uk_serie_realizada UNIQUE (sessao_id, exercicio_id, numero),
    CONSTRAINT ck_serie_realizada_ordem CHECK (ordem_exercicio >= 0),
    CONSTRAINT ck_serie_realizada_numero CHECK (numero >= 1),
    CONSTRAINT ck_serie_realizada_repeticoes CHECK (repeticoes BETWEEN 1 AND 100),
    CONSTRAINT ck_serie_realizada_carga CHECK (carga_kg IS NULL OR carga_kg BETWEEN 0 AND 1000)
);

CREATE INDEX ix_serie_realizada_exercicio ON serie_realizada (exercicio_id);