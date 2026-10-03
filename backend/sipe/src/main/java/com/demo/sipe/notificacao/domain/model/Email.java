package com.demo.sipe.notificacao.domain.model;

import java.util.List;
import java.util.Objects;

/**
 * Mensagem a enviar: texto simples em UTF-8, com anexos opcionais.
 */
public record Email(List<String> destinatarios, String assunto, String corpo, List<Anexo> anexos) {

    public record Anexo(String nome, String tipoMime, byte[] conteudo) {
    }

    public Email {
        destinatarios = List.copyOf(destinatarios);
        anexos = List.copyOf(anexos);
        Objects.requireNonNull(assunto);
        Objects.requireNonNull(corpo);
        if (destinatarios.isEmpty()) {
            throw new IllegalArgumentException("E-mail sem destinatários");
        }
    }
}
