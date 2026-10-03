package com.demo.sipe.configuracao.adapter.out.persistence;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.demo.sipe.configuracao.application.port.out.ConfiguracaoRepositoryPort;
import com.demo.sipe.configuracao.domain.model.Configuracao;

@Component
class ConfiguracaoPersistenceAdapter implements ConfiguracaoRepositoryPort {

    private final ConfiguracaoJpaRepository jpaRepository;

    ConfiguracaoPersistenceAdapter(ConfiguracaoJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<Configuracao> buscar() {
        return jpaRepository.findById(ConfiguracaoJpaEntity.ID_UNICO).map(ConfiguracaoJpaEntity::paraDominio);
    }

    @Override
    public boolean existe() {
        return jpaRepository.existsById(ConfiguracaoJpaEntity.ID_UNICO);
    }

    @Override
    public Configuracao salvar(Configuracao configuracao) {
        return jpaRepository.save(ConfiguracaoJpaEntity.de(configuracao)).paraDominio();
    }
}
