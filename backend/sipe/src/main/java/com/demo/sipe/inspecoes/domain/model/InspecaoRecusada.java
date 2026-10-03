package com.demo.sipe.inspecoes.domain.model;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.demo.sipe.compartilhado.domain.foto.FotoJpeg;

/**
 * Inspeção offline não gravada, com o que o Gestor precisa receber por e-mail (SIPE-25).
 *
 * @param descricoes texto atual dos itens do checklist, para listar as respostas
 */
public record InspecaoRecusada(DadosSincronizacao dados, MotivoNaoRegistrada motivo, UUID inspetorId,
        OffsetDateTime recebidaEm, Optional<FotoJpeg> foto, Map<UUID, String> descricoes) {
}
