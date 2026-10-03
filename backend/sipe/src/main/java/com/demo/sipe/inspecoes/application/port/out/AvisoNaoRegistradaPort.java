package com.demo.sipe.inspecoes.application.port.out;

import com.demo.sipe.inspecoes.domain.model.InspecaoRecusada;

/**
 * Avisa os Gestores por e-mail de uma inspeção offline não gravada (SIPE-25).
 */
public interface AvisoNaoRegistradaPort {

    /**
     * @throws com.demo.sipe.compartilhado.domain.exception.ServicoIndisponivelException se o aviso não puder ser
     *                                                                                    enviado (503: o aparelho
     *                                                                                    mantém a pendência)
     */
    void avisar(InspecaoRecusada inspecao);
}
