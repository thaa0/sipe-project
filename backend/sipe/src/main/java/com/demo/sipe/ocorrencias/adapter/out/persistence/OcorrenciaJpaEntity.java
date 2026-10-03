package com.demo.sipe.ocorrencias.adapter.out.persistence;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.demo.sipe.compartilhado.domain.foto.FotoJpeg;
import com.demo.sipe.ocorrencias.domain.model.Ocorrencia;
import com.demo.sipe.ocorrencias.domain.model.TipoOcorrencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "ocorrencia")
class OcorrenciaJpaEntity {

    @Id
    @Column(name = "id_ocorrencia")
    private UUID id;

    @Column(name = "extintor_id", nullable = false, updatable = false)
    private UUID extintorId;

    @Column(name = "usuario_id", nullable = false, updatable = false)
    private UUID usuarioId;

    @Column(nullable = false, updatable = false)
    private String tipo;

    @Column(nullable = false, updatable = false)
    private String descricao;

    @Column(updatable = false)
    private byte[] foto;

    @Column(name = "foto_mime", updatable = false)
    private String fotoMime;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    protected OcorrenciaJpaEntity() {
    }

    static OcorrenciaJpaEntity de(Ocorrencia ocorrencia) {
        OcorrenciaJpaEntity entidade = new OcorrenciaJpaEntity();
        entidade.id = ocorrencia.getId();
        entidade.extintorId = ocorrencia.getExtintorId();
        entidade.usuarioId = ocorrencia.getUsuarioId();
        entidade.tipo = ocorrencia.getTipo().getCodigo();
        entidade.descricao = ocorrencia.getDescricao();
        ocorrencia.getFoto().ifPresent(f -> {
            entidade.foto = f.getConteudo();
            entidade.fotoMime = f.getTipoMime();
        });
        entidade.criadoEm = ocorrencia.getCriadoEm();
        return entidade;
    }

    Ocorrencia paraDominio() {
        return Ocorrencia.reconstituir(id, extintorId, usuarioId,
                TipoOcorrencia.deCodigo(tipo).orElseThrow(() -> new IllegalStateException("Tipo: " + tipo)),
                descricao, foto == null ? null : FotoJpeg.reconstituir(foto), criadoEm);
    }
}
