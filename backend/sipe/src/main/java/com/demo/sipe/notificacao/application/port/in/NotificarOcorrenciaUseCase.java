package com.demo.sipe.notificacao.application.port.in;

import com.demo.sipe.ocorrencias.domain.model.OcorrenciaRegistrada;

/**
 * Avisa por e-mail todos os Gestores ativos, inclusive o autor se for Gestor (SIPE-27). Falha de envio é registrada
 * em log e não afeta a ocorrência, que já está gravada.
 */
public interface NotificarOcorrenciaUseCase {

    void notificar(OcorrenciaRegistrada ocorrencia);
}
