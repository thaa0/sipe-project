package com.demo.sipe.extintores.adapter.in.web;

import java.util.List;

import com.demo.sipe.compartilhado.domain.paginacao.Pagina;
import com.demo.sipe.extintores.application.port.in.ExtintorDetalhado;

record PaginaExtintoresResposta(List<ExtintorResposta> itens, int pagina, int tamanho, long total, int totalPaginas) {

    static PaginaExtintoresResposta de(Pagina<ExtintorDetalhado> pagina) {
        return new PaginaExtintoresResposta(pagina.itens().stream().map(ExtintorResposta::de).toList(),
                pagina.numero(), pagina.tamanho(), pagina.total(), pagina.totalPaginas());
    }
}
