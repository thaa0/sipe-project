package com.demo.sipe.ocorrencias.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Evento publicado quando uma ocorrência é gravada. Quem o consome (o aviso por e-mail da SIPE-27) só o recebe
 * depois do commit. A foto vem junto (até 1 MB) para seguir anexa, sem nova consulta ao banco.
 */
public record OcorrenciaRegistrada(UUID idOcorrencia, UUID extintorId, UUID usuarioId, TipoOcorrencia tipo,
        String descricao, OffsetDateTime criadoEm, byte[] foto) {

    public static OcorrenciaRegistrada de(Ocorrencia ocorrencia) {
        return new OcorrenciaRegistrada(ocorrencia.getId(), ocorrencia.getExtintorId(), ocorrencia.getUsuarioId(),
                ocorrencia.getTipo(), ocorrencia.getDescricao(), ocorrencia.getCriadoEm(),
                ocorrencia.getFoto().map(f -> f.getConteudo()).orElse(null));
    }

    public boolean temFoto() {
        return foto != null;
    }
}
