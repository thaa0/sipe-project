package com.demo.sipe.inspecoes.domain.model;

/**
 * Inspeção completa para consulta: itens com o texto da época, na ordem do checklist, e quem a registrou.
 */
public record DetalheInspecao(Inspecao inspecao, String codExtintor, String nomeInspetor) {
}
