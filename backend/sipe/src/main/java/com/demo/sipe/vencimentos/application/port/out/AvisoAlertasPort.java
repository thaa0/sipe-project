package com.demo.sipe.vencimentos.application.port.out;

import java.time.LocalDate;
import java.util.List;

import com.demo.sipe.vencimentos.domain.model.AlertaPendente;

/**
 * Envia o e-mail consolidado aos Gestores (módulo notificacao).
 */
public interface AvisoAlertasPort {

    /**
     * @return true se foi enviado; false se não havia Gestor ativo
     * @throws com.demo.sipe.vencimentos.application.exception.FalhaAvisoException se o envio falhar
     */
    boolean avisar(List<AlertaPendente> aVencer, List<AlertaPendente> vencidos, LocalDate hoje);
}
