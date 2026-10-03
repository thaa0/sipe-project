-- SIPE-09: antecedência do alerta passa a ser no mínimo 1 dia (era >= 0 na SIPE-02).
UPDATE configuracao SET dias_antecedencia_alerta = 1 WHERE dias_antecedencia_alerta < 1;

ALTER TABLE configuracao DROP CONSTRAINT ck_configuracao_antecedencia;
ALTER TABLE configuracao ADD CONSTRAINT ck_configuracao_antecedencia CHECK (dias_antecedencia_alerta >= 1);
