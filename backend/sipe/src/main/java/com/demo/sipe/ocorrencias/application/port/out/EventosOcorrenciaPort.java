package com.demo.sipe.ocorrencias.application.port.out;

import com.demo.sipe.ocorrencias.domain.model.OcorrenciaRegistrada;

/**
 * Publica os eventos das ocorrências. A entrega aos interessados acontece só após o commit da transação.
 */
public interface EventosOcorrenciaPort {

    void publicar(OcorrenciaRegistrada evento);
}
