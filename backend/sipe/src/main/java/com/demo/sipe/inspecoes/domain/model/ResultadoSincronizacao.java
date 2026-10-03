package com.demo.sipe.inspecoes.domain.model;

import java.util.Optional;
import java.util.UUID;

/**
 * Registrada (com o id gerado no servidor) ou não registrada (com o motivo; o Gestor já foi avisado por e-mail).
 */
public record ResultadoSincronizacao(UUID idInspecao, MotivoNaoRegistrada motivo) {

    public static ResultadoSincronizacao registrada(UUID idInspecao) {
        return new ResultadoSincronizacao(idInspecao, null);
    }

    public static ResultadoSincronizacao naoRegistrada(MotivoNaoRegistrada motivo) {
        return new ResultadoSincronizacao(null, motivo);
    }

    public boolean foiRegistrada() {
        return idInspecao != null;
    }

    public Optional<MotivoNaoRegistrada> motivoNaoRegistrada() {
        return Optional.ofNullable(motivo);
    }
}
