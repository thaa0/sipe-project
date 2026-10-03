package com.demo.sipe.inspecoes.domain.model;

import java.util.UUID;

import com.demo.sipe.compartilhado.domain.paginacao.Pagina;

/**
 * Uma página do histórico de inspeções de um extintor, com o código para o cabeçalho da tela.
 */
public record HistoricoInspecoes(UUID idExtintor, String codExtintor, Pagina<ResumoInspecao> inspecoes) {
}
