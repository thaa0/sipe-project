-- SIPE-10: itens do checklist de inspeção (iguais para todos os tipos de extintor).
-- Itens nunca são apagados, só desativados. A instância começa sem itens (lista padrão não definida na Fonte).

CREATE TABLE item_checklist (
    id_item_checklist  uuid        PRIMARY KEY,
    descricao          text        NOT NULL,
    ordem              integer     NOT NULL,
    ativo              boolean     NOT NULL DEFAULT true,
    criado_em          timestamptz NOT NULL,
    CONSTRAINT ck_item_checklist_descricao CHECK (length(trim(descricao)) > 0),
    CONSTRAINT ck_item_checklist_ordem CHECK (ordem >= 1)
);

CREATE INDEX ix_item_checklist_ordem ON item_checklist (ativo, ordem);
