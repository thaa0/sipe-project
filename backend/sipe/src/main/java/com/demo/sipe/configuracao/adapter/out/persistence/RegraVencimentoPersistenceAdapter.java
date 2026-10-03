package com.demo.sipe.configuracao.adapter.out.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.demo.sipe.configuracao.application.port.out.RegraVencimentoRepositoryPort;
import com.demo.sipe.configuracao.domain.model.RegraVencimento;
import com.demo.sipe.configuracao.domain.model.TipoAgente;

@Component
class RegraVencimentoPersistenceAdapter implements RegraVencimentoRepositoryPort {

    private final RegraVencimentoJpaRepository jpaRepository;

    RegraVencimentoPersistenceAdapter(RegraVencimentoJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<RegraVencimento> listar() {
        return jpaRepository.findAll().stream().map(RegraVencimentoJpaEntity::paraDominio).toList();
    }

    @Override
    public Optional<RegraVencimento> buscarPorTipo(TipoAgente tipoAgente) {
        return jpaRepository.findByTipoAgente(tipoAgente).map(RegraVencimentoJpaEntity::paraDominio);
    }

    @Override
    public RegraVencimento salvar(RegraVencimento regra) {
        return jpaRepository.save(RegraVencimentoJpaEntity.de(regra)).paraDominio();
    }
}
