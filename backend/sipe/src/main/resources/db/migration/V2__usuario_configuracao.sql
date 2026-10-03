-- SIPE-02: usuários e configuração única da instância.

CREATE TABLE usuario (
    id_usuario  uuid         PRIMARY KEY,
    nome        varchar(150) NOT NULL,
    email       varchar(255) NOT NULL,
    senha_hash  varchar(100) NOT NULL,
    perfil      varchar(20)  NOT NULL,
    ativo       boolean      NOT NULL DEFAULT true,
    criado_em   timestamptz  NOT NULL,
    CONSTRAINT uq_usuario_email UNIQUE (email),
    CONSTRAINT ck_usuario_perfil CHECK (perfil IN ('admin', 'gestor', 'inspetor'))
);

CREATE TABLE configuracao (
    id_config                 smallint    PRIMARY KEY,
    frequencia_inspecao_dias  integer     NOT NULL,
    dias_antecedencia_alerta  integer     NOT NULL,
    atualizado_em             timestamptz NOT NULL,
    CONSTRAINT ck_configuracao_unica CHECK (id_config = 1),
    CONSTRAINT ck_configuracao_frequencia CHECK (frequencia_inspecao_dias >= 1),
    CONSTRAINT ck_configuracao_antecedencia CHECK (dias_antecedencia_alerta >= 0)
);
