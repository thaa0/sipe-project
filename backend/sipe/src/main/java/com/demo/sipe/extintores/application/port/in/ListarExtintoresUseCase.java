package com.demo.sipe.extintores.application.port.in;

import com.demo.sipe.compartilhado.domain.paginacao.Pagina;
import com.demo.sipe.compartilhado.domain.paginacao.Paginacao;
import com.demo.sipe.extintores.domain.model.FiltroExtintores;

public interface ListarExtintoresUseCase {

    /** Extintores com os vencimentos calculados, em ordem de código. */
    Pagina<ExtintorDetalhado> listar(FiltroExtintores filtro, Paginacao paginacao);
}
