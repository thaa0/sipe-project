-- SIPE-11: extintores. id_extintor (UUID) é o conteúdo do QR; cod_extintor segue a convenção do campus.

CREATE TABLE extintor (
    id_extintor                     uuid          PRIMARY KEY,
    cod_extintor                    varchar(50)   NOT NULL,
    tipo_agente                     varchar(20)   NOT NULL,
    capacidade                      varchar(30)   NOT NULL,
    data_fabricacao                 date          NOT NULL,
    data_ultima_recarga             date,
    data_ultimo_teste_hidrostatico  date,
    data_ultima_inspecao            date          NOT NULL,
    localizacao                     varchar(200)  NOT NULL,
    posicao_x                       numeric(9, 6),
    posicao_y                       numeric(9, 6),
    situacao                        varchar(20)   NOT NULL,
    ativo                           boolean       NOT NULL DEFAULT true,
    criado_em                       timestamptz   NOT NULL,
    CONSTRAINT uq_extintor_cod UNIQUE (cod_extintor),
    CONSTRAINT ck_extintor_tipo CHECK (tipo_agente IN ('po_quimico', 'agua', 'co2')),
    CONSTRAINT ck_extintor_situacao CHECK (situacao IN ('em_dia', 'vencido', 'pendente_recarga'))
);

CREATE INDEX ix_extintor_situacao ON extintor (ativo, situacao);
