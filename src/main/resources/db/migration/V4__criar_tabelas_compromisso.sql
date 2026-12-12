CREATE TABLE compromisso (
    id          UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    usuario_id  UUID         NOT NULL,
    titulo      VARCHAR(100) NOT NULL,
    categoria   VARCHAR(20)  NOT NULL,
    dias_semana SMALLINT     NOT NULL,
    horario     TIME,
    notificar   BOOLEAN      NOT NULL DEFAULT false,
    ativo       BOOLEAN      NOT NULL DEFAULT true,
    criado_em   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT fk_compromisso_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE,
    CONSTRAINT ck_compromisso_categoria CHECK (categoria IN ('FITNESS', 'ESTUDO', 'LEMBRETE', 'OUTRO')),
    CONSTRAINT ck_compromisso_dias_semana CHECK (dias_semana BETWEEN 1 AND 127),
    CONSTRAINT ck_compromisso_notificar_exige_horario CHECK (notificar = false OR horario IS NOT NULL)
);

CREATE INDEX idx_compromisso_usuario ON compromisso (usuario_id);

CREATE TABLE compromisso_conclusao (
    id             UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    compromisso_id UUID        NOT NULL,
    data           DATE        NOT NULL,
    concluido_em   TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT fk_conclusao_compromisso FOREIGN KEY (compromisso_id) REFERENCES compromisso (id) ON DELETE CASCADE,
    CONSTRAINT uk_conclusao_compromisso_data UNIQUE (compromisso_id, data)
);