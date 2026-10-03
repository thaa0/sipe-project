package com.demo.sipe.notificacao.domain.exception;

/**
 * O servidor SMTP não aceitou a mensagem (fora do ar, credenciais, destinatário recusado...).
 */
public class EnvioEmailException extends RuntimeException {

    public EnvioEmailException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
