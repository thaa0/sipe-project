package com.demo.sipe.notificacao.application.port.in;

import java.util.UUID;

/**
 * Admin confere o SMTP da instância mandando um e-mail para si mesmo (SIPE-29).
 */
public interface EnviarEmailTesteUseCase {

    /**
     * @return o e-mail de destino
     * @throws com.demo.sipe.compartilhado.domain.exception.ServicoIndisponivelException se o SMTP falhar (503), com
     *                                                                                    o motivo para diagnóstico
     */
    String enviar(UUID idAdmin);
}
