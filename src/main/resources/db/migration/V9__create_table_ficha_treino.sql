CREATE TABLE ficha_treino (
    id             UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    usuario_id     UUID         NOT NULL,
    letra          VARCHAR(1)   NOT NULL,
    titulo         VARCHAR(60)  NOT NULL,
    descricao      VARCHAR(280),
    ativa          BOOLEAN      NOT NULL DEFAULT true,
    criado_em      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    atualizado_em  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT fk_ficha_treino_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE,
    CONSTRAINT ck_ficha_treino_letra CHECK (letra ~ '^[A-Z]$')
);

CREATE UNIQUE INDEX uk_ficha_treino_usuario_letra ON ficha_treino (usuario_id, letra) WHERE ativa;

CREATE TABLE ficha_treino_exercicio (
    ficha_id      UUID      NOT NULL,
    ordem         SMALLINT  NOT NULL,
    exercicio_id  UUID      NOT NULL,
    CONSTRAINT pk_ficha_treino_exercicio PRIMARY KEY (ficha_id, ordem),
    CONSTRAINT fk_ficha_treino_exercicio_ficha FOREIGN KEY (ficha_id) REFERENCES ficha_treino (id) ON DELETE CASCADE,
    CONSTRAINT fk_ficha_treino_exercicio_exercicio FOREIGN KEY (exercicio_id) REFERENCES exercicio (id),
    CONSTRAINT ck_ficha_treino_exercicio_ordem CHECK (ordem >= 0),
    CONSTRAINT uk_ficha_treino_exercicio UNIQUE (ficha_id, exercicio_id) DEFERRABLE INITIALLY DEFERRED
);