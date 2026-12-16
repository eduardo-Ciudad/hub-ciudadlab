
CREATE TABLE exercicio (
    id               UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    usuario_id       UUID,
    codigo_catalogo  VARCHAR(80),
    nome             VARCHAR(100) NOT NULL,
    nome_pt          VARCHAR(100),
    grupo_muscular   VARCHAR(20)  NOT NULL,
    equipamento      VARCHAR(20),
    categoria        VARCHAR(25)  NOT NULL,
    imagem_inicio    VARCHAR(200),
    imagem_fim       VARCHAR(200),
    instrucoes       TEXT,
    ativo            BOOLEAN      NOT NULL DEFAULT true,
    criado_em        TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT fk_exercicio_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE,
    CONSTRAINT uk_exercicio_codigo_catalogo UNIQUE (codigo_catalogo),
    CONSTRAINT ck_exercicio_origem CHECK ((usuario_id IS NULL) = (codigo_catalogo IS NOT NULL))
);

CREATE UNIQUE INDEX uk_exercicio_usuario_nome ON exercicio (usuario_id, lower(nome)) WHERE usuario_id IS NOT NULL AND ativo;

CREATE INDEX ix_exercicio_grupo_muscular ON exercicio (grupo_muscular);