-- SIPE-08: prazos de vencimento por tipo de agente (meses). Valores iniciais da norma institucional do IFBA (Fonte §3.1).

CREATE TABLE regra_vencimento (
    id_regra                        uuid        PRIMARY KEY,
    tipo_agente                     varchar(20) NOT NULL,
    prazo_recarga_meses             integer     NOT NULL,
    prazo_teste_hidrostatico_meses  integer     NOT NULL,
    CONSTRAINT uq_regra_vencimento_tipo UNIQUE (tipo_agente),
    CONSTRAINT ck_regra_vencimento_tipo CHECK (tipo_agente IN ('po_quimico', 'agua', 'co2')),
    CONSTRAINT ck_regra_vencimento_recarga CHECK (prazo_recarga_meses >= 1),
    CONSTRAINT ck_regra_vencimento_teste CHECK (prazo_teste_hidrostatico_meses >= 1)
);

INSERT INTO regra_vencimento (id_regra, tipo_agente, prazo_recarga_meses, prazo_teste_hidrostatico_meses) VALUES
    (gen_random_uuid(), 'po_quimico', 12, 60),
    (gen_random_uuid(), 'agua',       12, 60),
    (gen_random_uuid(), 'co2',         6, 60);
