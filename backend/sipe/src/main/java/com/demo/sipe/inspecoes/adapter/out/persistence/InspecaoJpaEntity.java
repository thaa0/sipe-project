package com.demo.sipe.inspecoes.adapter.out.persistence;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.demo.sipe.compartilhado.domain.foto.FotoJpeg;
import com.demo.sipe.inspecoes.domain.model.Inspecao;
import com.demo.sipe.inspecoes.domain.model.StatusGeral;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/**
 * Inspeção imutável: todas as colunas são {@code updatable = false}.
 */
@Entity
@Table(name = "inspecao")
class InspecaoJpaEntity {

    @Id
    @Column(name = "id_inspecao")
    private UUID id;

    @Column(name = "extintor_id", nullable = false, updatable = false)
    private UUID extintorId;

    @Column(name = "inspetor_id", nullable = false, updatable = false)
    private UUID inspetorId;

    @Column(name = "data_inspecao", nullable = false, updatable = false)
    private OffsetDateTime dataInspecao;

    @Column(name = "status_geral", nullable = false, updatable = false)
    private String statusGeral;

    @Column(name = "observacao_geral", updatable = false)
    private String observacaoGeral;

    @Column(name = "foto_anexo", updatable = false)
    private byte[] fotoAnexo;

    @Column(name = "foto_mime", updatable = false)
    private String fotoMime;

    @Column(name = "recarga_realizada_em", updatable = false)
    private LocalDate recargaRealizadaEm;

    @Column(name = "teste_hidrostatico_realizado_em", updatable = false)
    private LocalDate testeHidrostaticoRealizadoEm;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    @OneToMany(cascade = { CascadeType.PERSIST, CascadeType.MERGE })
    @JoinColumn(name = "inspecao_id", nullable = false, updatable = false)
    private List<InspecaoItemJpaEntity> itens = new ArrayList<>();

    protected InspecaoJpaEntity() {
    }

    static InspecaoJpaEntity de(Inspecao inspecao) {
        InspecaoJpaEntity entidade = new InspecaoJpaEntity();
        entidade.id = inspecao.getId();
        entidade.extintorId = inspecao.getExtintorId();
        entidade.inspetorId = inspecao.getInspetorId();
        entidade.dataInspecao = inspecao.getDataInspecao();
        entidade.statusGeral = inspecao.getStatusGeral().getCodigo();
        entidade.observacaoGeral = inspecao.getObservacaoGeral();
        inspecao.getFoto().ifPresent(foto -> {
            entidade.fotoAnexo = foto.getConteudo();
            entidade.fotoMime = foto.getTipoMime();
        });
        entidade.recargaRealizadaEm = inspecao.getRecargaRealizadaEm();
        entidade.testeHidrostaticoRealizadoEm = inspecao.getTesteHidrostaticoRealizadoEm();
        entidade.criadoEm = inspecao.getCriadoEm();
        inspecao.getItens().forEach(item -> entidade.itens.add(InspecaoItemJpaEntity.de(item)));
        return entidade;
    }

    Inspecao paraDominio() {
        return Inspecao.reconstituir(id, extintorId, inspetorId, dataInspecao,
                StatusGeral.deCodigo(statusGeral)
                        .orElseThrow(() -> new IllegalStateException("Status geral: " + statusGeral)),
                observacaoGeral, fotoAnexo == null ? null : FotoJpeg.reconstituir(fotoAnexo), recargaRealizadaEm,
                testeHidrostaticoRealizadoEm, criadoEm,
                itens.stream().map(InspecaoItemJpaEntity::paraDominio).toList());
    }
}
