package com.demo.sipe.notificacao.domain.model;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Inspeção offline que a sincronização não gravou (extintor inexistente ou desativado), com tudo o que o Gestor
 * precisa para não perder a informação (Fonte §3.4.1). Textos já prontos para pessoas, exceto datas.
 *
 * @param motivo        "inexistente" ou "desativado"
 * @param origem        "QR" ou "digitado"
 * @param dataInspecao  hora do aparelho, com o fuso informado por ele
 */
public record InspecaoNaoRegistrada(String motivo, String codigoInformado, String origem, UUID inspetorId,
        OffsetDateTime dataInspecao, OffsetDateTime recebidaEm, String statusGeral, String observacaoGeral,
        List<Item> itens, LocalDate recargaRealizadaEm, LocalDate testeHidrostaticoRealizadoEm, byte[] foto) {

    public record Item(String descricao, String status, String observacao) {
    }

    public InspecaoNaoRegistrada {
        itens = List.copyOf(itens);
    }
}
