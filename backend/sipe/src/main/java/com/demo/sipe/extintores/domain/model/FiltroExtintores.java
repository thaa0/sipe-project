package com.demo.sipe.extintores.domain.model;

import com.demo.sipe.configuracao.domain.model.TipoAgente;

/**
 * Filtros da listagem. {@code ativo} nulo = todos; {@code busca} procura no código e na localização.
 */
public record FiltroExtintores(Boolean ativo, SituacaoExtintor situacao, TipoAgente tipoAgente, String busca) {

    public FiltroExtintores {
        busca = busca == null || busca.isBlank() ? null : busca.trim();
    }

    /** Padrão da tela: só ativos. */
    public static FiltroExtintores padrao() {
        return new FiltroExtintores(true, null, null, null);
    }
}
