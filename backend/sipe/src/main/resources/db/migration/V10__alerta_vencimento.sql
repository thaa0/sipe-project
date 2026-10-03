-- SIPE-28: alertas de vencimento já enviados (aviso antecipado e aviso único após vencer).
-- A restrição única garante que a mesma fase de um vencimento não seja avisada duas vezes.

CREATE TABLE alerta_vencimento (
    id_alerta        uuid         PRIMARY KEY,
    extintor_id      uuid         NOT NULL REFERENCES extintor (id_extintor),
    tipo_vencimento  varchar(20)  NOT NULL,
    fase             varchar(20)  NOT NULL,
    data_vencimento  date         NOT NULL,
    enviado_em       timestamptz  NOT NULL,
    CONSTRAINT uq_alerta_vencimento UNIQUE (extintor_id, tipo_vencimento, fase, data_vencimento),
    CONSTRAINT ck_alerta_tipo CHECK (tipo_vencimento IN ('recarga', 'teste_hidrostatico', 'inspecao')),
    CONSTRAINT ck_alerta_fase CHECK (fase IN ('antecipado', 'vencido'))
);
