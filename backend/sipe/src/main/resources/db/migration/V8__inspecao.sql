-- SIPE-21: inspeções (imutáveis) e seus itens, com o texto do item na época (descricao_item).

CREATE TABLE inspecao (
    id_inspecao                      uuid         PRIMARY KEY,
    extintor_id                      uuid         NOT NULL REFERENCES extintor (id_extintor),
    inspetor_id                      uuid         NOT NULL REFERENCES usuario (id_usuario),
    data_inspecao                    timestamptz  NOT NULL,
    status_geral                     varchar(20)  NOT NULL,
    observacao_geral                 text,
    foto_anexo                       bytea,
    foto_mime                        varchar(50),
    recarga_realizada_em             date,
    teste_hidrostatico_realizado_em  date,
    criado_em                        timestamptz  NOT NULL,
    CONSTRAINT ck_inspecao_status_geral CHECK (status_geral IN ('conforme', 'nao_conforme')),
    CONSTRAINT ck_inspecao_foto CHECK ((foto_anexo IS NULL) = (foto_mime IS NULL))
);

CREATE INDEX ix_inspecao_extintor_data ON inspecao (extintor_id, data_inspecao DESC);

CREATE TABLE inspecao_item (
    id_inspecao_item   uuid         PRIMARY KEY,
    inspecao_id        uuid         NOT NULL REFERENCES inspecao (id_inspecao),
    item_checklist_id  uuid         NOT NULL REFERENCES item_checklist (id_item_checklist),
    descricao_item     text         NOT NULL,
    status             varchar(20)  NOT NULL,
    observacao         text,
    CONSTRAINT uq_inspecao_item UNIQUE (inspecao_id, item_checklist_id),
    CONSTRAINT ck_inspecao_item_status CHECK (status IN ('conforme', 'nao_conforme', 'nao_aplicavel'))
);
