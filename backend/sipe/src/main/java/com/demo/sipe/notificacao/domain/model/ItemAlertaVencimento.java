package com.demo.sipe.notificacao.domain.model;

import java.time.LocalDate;

/**
 * Uma linha do e-mail de alertas: qual extintor, o que vence (ex.: "Recarga") e quando.
 */
public record ItemAlertaVencimento(String codExtintor, String localizacao, String oQueVence,
        LocalDate dataVencimento) {
}
