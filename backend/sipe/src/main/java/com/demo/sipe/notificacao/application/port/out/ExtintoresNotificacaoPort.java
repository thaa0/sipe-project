package com.demo.sipe.notificacao.application.port.out;

import java.util.Optional;
import java.util.UUID;

/**
 * Identificação do extintor para os e-mails (módulo extintores), ativo ou não.
 */
public interface ExtintoresNotificacaoPort {

    record ExtintorResumo(String codExtintor, String localizacao) {
    }

    Optional<ExtintorResumo> resumo(UUID idExtintor);
}
