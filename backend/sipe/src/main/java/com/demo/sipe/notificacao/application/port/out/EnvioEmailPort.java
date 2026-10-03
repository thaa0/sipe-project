package com.demo.sipe.notificacao.application.port.out;

import com.demo.sipe.notificacao.domain.model.Email;

public interface EnvioEmailPort {

    /** @throws com.demo.sipe.notificacao.domain.exception.EnvioEmailException se o SMTP recusar ou falhar */
    void enviar(Email email);
}
