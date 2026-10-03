package com.demo.sipe.vencimentos.adapter.out.persistence;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

import com.demo.sipe.vencimentos.domain.model.ChaveAlerta;
import com.demo.sipe.vencimentos.domain.model.FaseAlerta;
import com.demo.sipe.vencimentos.domain.model.TipoVencimento;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "alerta_vencimento")
class AlertaVencimentoJpaEntity {

    @Id
    @Column(name = "id_alerta")
    private UUID id;

    @Column(name = "extintor_id", nullable = false, updatable = false)
    private UUID extintorId;

    @Column(name = "tipo_vencimento", nullable = false, updatable = false)
    private String tipoVencimento;

    @Column(nullable = false, updatable = false)
    private String fase;

    @Column(name = "data_vencimento", nullable = false, updatable = false)
    private LocalDate dataVencimento;

    @Column(name = "enviado_em", nullable = false, updatable = false)
    private OffsetDateTime enviadoEm;

    protected AlertaVencimentoJpaEntity() {
    }

    static AlertaVencimentoJpaEntity de(ChaveAlerta chave, OffsetDateTime enviadoEm) {
        AlertaVencimentoJpaEntity entidade = new AlertaVencimentoJpaEntity();
        entidade.id = UUID.randomUUID();
        entidade.extintorId = chave.extintorId();
        entidade.tipoVencimento = chave.tipo().getCodigo();
        entidade.fase = chave.fase().getCodigo();
        entidade.dataVencimento = chave.dataVencimento();
        entidade.enviadoEm = enviadoEm;
        return entidade;
    }

    ChaveAlerta chave() {
        return new ChaveAlerta(extintorId, TipoVencimento.deCodigo(tipoVencimento), FaseAlerta.deCodigo(fase),
                dataVencimento);
    }
}
