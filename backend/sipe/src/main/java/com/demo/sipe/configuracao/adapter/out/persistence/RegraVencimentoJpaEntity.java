package com.demo.sipe.configuracao.adapter.out.persistence;

import java.util.UUID;

import com.demo.sipe.configuracao.domain.model.RegraVencimento;
import com.demo.sipe.configuracao.domain.model.TipoAgente;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "regra_vencimento")
class RegraVencimentoJpaEntity {

    @Id
    @Column(name = "id_regra")
    private UUID id;

    @Column(name = "tipo_agente", nullable = false, unique = true, updatable = false)
    private TipoAgente tipoAgente;

    @Column(name = "prazo_recarga_meses", nullable = false)
    private int prazoRecargaMeses;

    @Column(name = "prazo_teste_hidrostatico_meses", nullable = false)
    private int prazoTesteHidrostaticoMeses;

    protected RegraVencimentoJpaEntity() {
    }

    static RegraVencimentoJpaEntity de(RegraVencimento regra) {
        RegraVencimentoJpaEntity entidade = new RegraVencimentoJpaEntity();
        entidade.id = regra.getId();
        entidade.tipoAgente = regra.getTipoAgente();
        entidade.prazoRecargaMeses = regra.getPrazoRecargaMeses();
        entidade.prazoTesteHidrostaticoMeses = regra.getPrazoTesteHidrostaticoMeses();
        return entidade;
    }

    RegraVencimento paraDominio() {
        return RegraVencimento.reconstituir(id, tipoAgente, prazoRecargaMeses, prazoTesteHidrostaticoMeses);
    }
}
