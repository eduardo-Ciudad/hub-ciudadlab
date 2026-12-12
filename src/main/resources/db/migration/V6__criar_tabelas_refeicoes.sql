CREATE TABLE refeicao (
    id         UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    usuario_id UUID        NOT NULL,
    nome       VARCHAR(50) NOT NULL,
    horario    TIME,
    ativa      BOOLEAN     NOT NULL DEFAULT true,
    criado_em  TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT fk_refeicao_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE
);

CREATE UNIQUE INDEX uk_refeicao_usuario_nome ON refeicao (usuario_id, lower(nome));

CREATE TABLE registro_refeicao (
    id            UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    refeicao_id   UUID        NOT NULL,
    data          DATE        NOT NULL,
    registrado_em TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT fk_registro_refeicao FOREIGN KEY (refeicao_id) REFERENCES refeicao (id) ON DELETE CASCADE,
    CONSTRAINT uk_registro_refeicao_data UNIQUE (refeicao_id, data)
);