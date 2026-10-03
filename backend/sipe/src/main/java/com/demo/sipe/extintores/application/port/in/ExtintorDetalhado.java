package com.demo.sipe.extintores.application.port.in;

import com.demo.sipe.extintores.domain.model.Extintor;
import com.demo.sipe.extintores.domain.model.Vencimentos;

/**
 * Extintor com os vencimentos calculados pelas regras vigentes.
 */
public record ExtintorDetalhado(Extintor extintor, Vencimentos vencimentos) {
}
