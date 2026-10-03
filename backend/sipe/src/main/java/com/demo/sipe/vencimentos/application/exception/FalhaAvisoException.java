package com.demo.sipe.vencimentos.application.exception;

/**
 * O aviso não pôde ser enviado (ex.: SMTP fora do ar). Nada é registrado e a próxima execução tenta de novo.
 */
public class FalhaAvisoException extends RuntimeException {

    public FalhaAvisoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
