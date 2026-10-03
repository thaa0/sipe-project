package com.demo.sipe.extintores.domain.model;

import java.util.List;

/**
 * Modelo padrão da planilha de carga em lote (Fonte §3.5): colunas de nomes fixos, nesta ordem.
 */
public final class ModeloPlanilha {

    public static final List<String> COLUNAS = List.of("cod_extintor", "tipo_agente", "capacidade",
            "data_fabricacao", "data_ultima_recarga", "data_ultimo_teste_hidrostatico", "data_ultima_inspecao",
            "localizacao");

    public static final String SEPARADOR = ";";

    private ModeloPlanilha() {
    }

    public static String cabecalho() {
        return String.join(SEPARADOR, COLUNAS);
    }

    public static DadosBrutosExtintor dadosDa(List<String> valores) {
        return new DadosBrutosExtintor(valores.get(0), valores.get(1), valores.get(2), valores.get(3),
                valores.get(4), valores.get(5), valores.get(6), valores.get(7));
    }
}
