package com.demo.sipe.ocorrencias.domain.model;

import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.demo.sipe.compartilhado.domain.foto.FotoJpeg;

/**
 * Ocorrência sobre um extintor (Fonte §3.3), aberta por Gestor ou Inspetor. Sem status de resolução no MVP.
 */
public final class Ocorrencia {

    private final UUID id;
    private final UUID extintorId;
    private final UUID usuarioId;
    private final TipoOcorrencia tipo;
    private final String descricao;
    private final FotoJpeg foto;
    private final OffsetDateTime criadoEm;

    private Ocorrencia(UUID id, UUID extintorId, UUID usuarioId, TipoOcorrencia tipo, String descricao,
            FotoJpeg foto, OffsetDateTime criadoEm) {
        this.id = Objects.requireNonNull(id);
        this.extintorId = Objects.requireNonNull(extintorId);
        this.usuarioId = Objects.requireNonNull(usuarioId);
        this.tipo = Objects.requireNonNull(tipo);
        this.descricao = Objects.requireNonNull(descricao);
        this.foto = foto;
        this.criadoEm = Objects.requireNonNull(criadoEm);
    }

    public static Ocorrencia registrar(DadosOcorrencia dados, UUID usuarioId, Optional<FotoJpeg> foto,
            OffsetDateTime agora) {
        return new Ocorrencia(UUID.randomUUID(), dados.extintorId(), usuarioId, dados.tipo(), dados.descricao(),
                foto.orElse(null), agora);
    }

    public static Ocorrencia reconstituir(UUID id, UUID extintorId, UUID usuarioId, TipoOcorrencia tipo,
            String descricao, FotoJpeg foto, OffsetDateTime criadoEm) {
        return new Ocorrencia(id, extintorId, usuarioId, tipo, descricao, foto, criadoEm);
    }

    public UUID getId() {
        return id;
    }

    public UUID getExtintorId() {
        return extintorId;
    }

    public UUID getUsuarioId() {
        return usuarioId;
    }

    public TipoOcorrencia getTipo() {
        return tipo;
    }

    public String getDescricao() {
        return descricao;
    }

    public Optional<FotoJpeg> getFoto() {
        return Optional.ofNullable(foto);
    }

    public OffsetDateTime getCriadoEm() {
        return criadoEm;
    }
}
