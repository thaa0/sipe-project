package com.demo.sipe.notificacao.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Destinatários e autores das notificações (módulo usuarios).
 */
public interface UsuariosNotificacaoPort {

    record Contato(String nome, String email) {
    }

    /** E-mails dos Gestores ativos. */
    List<String> emailsGestoresAtivos();

    Optional<Contato> contato(UUID idUsuario);
}
