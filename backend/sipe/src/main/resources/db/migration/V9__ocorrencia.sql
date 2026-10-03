-- SIPE-26: ocorrências (uso emergencial, dano, extravio/furto, outro), com foto opcional.

CREATE TABLE ocorrencia (
    id_ocorrencia  uuid         PRIMARY KEY,
    extintor_id    uuid         NOT NULL REFERENCES extintor (id_extintor),
    usuario_id     uuid         NOT NULL REFERENCES usuario (id_usuario),
    tipo           varchar(20)  NOT NULL,
    descricao      text         NOT NULL,
    foto           bytea,
    foto_mime      varchar(50),
    criado_em      timestamptz  NOT NULL,
    CONSTRAINT ck_ocorrencia_tipo CHECK (tipo IN ('uso_emergencial', 'dano', 'extravio_furto', 'outro')),
    CONSTRAINT ck_ocorrencia_descricao CHECK (length(trim(descricao)) > 0),
    CONSTRAINT ck_ocorrencia_foto CHECK ((foto IS NULL) = (foto_mime IS NULL))
);

CREATE INDEX ix_ocorrencia_extintor ON ocorrencia (extintor_id, criado_em DESC);
