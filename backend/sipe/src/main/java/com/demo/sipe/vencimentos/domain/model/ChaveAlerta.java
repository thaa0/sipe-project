package com.demo.sipe.vencimentos.domain.model;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Identifica um alerta já enviado: o mesmo extintor, tipo, fase e data de vencimento não é avisado de novo.
 * Se a data de vencimento muda (ex.: recarga registrada), é um alerta novo.
 */
public record ChaveAlerta(UUID extintorId, TipoVencimento tipo, FaseAlerta fase, LocalDate dataVencimento) {
}
