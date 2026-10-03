package com.demo.sipe.notificacao.application.port.in;

import com.demo.sipe.notificacao.domain.model.InspecaoNaoRegistrada;

/**
 * Envia aos Gestores ativos os dados de uma inspeção que a sincronização não gravou (SIPE-25). Síncrono: se falhar,
 * quem chama responde erro e o aparelho mantém a pendência para reenviar.
 */
public interface NotificarInspecaoNaoRegistradaUseCase {

    /**
     * @throws com.demo.sipe.notificacao.domain.exception.EnvioEmailException se o SMTP falhar ou se não houver
     *                                                                         Gestor ativo para receber
     */
    void notificar(InspecaoNaoRegistrada inspecao);
}
