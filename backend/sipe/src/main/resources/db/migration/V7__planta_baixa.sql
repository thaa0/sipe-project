-- SIPE-16: planta baixa da instância (uma só, id sempre 1). A imagem fica no banco (Fonte §7.1).

CREATE TABLE planta_baixa (
    id_planta      smallint     PRIMARY KEY,
    imagem         bytea        NOT NULL,
    tipo_mime      varchar(50)  NOT NULL,
    atualizado_em  timestamptz  NOT NULL,
    CONSTRAINT ck_planta_baixa_unica CHECK (id_planta = 1),
    CONSTRAINT ck_planta_baixa_tipo CHECK (tipo_mime IN ('image/png', 'image/jpeg'))
);
