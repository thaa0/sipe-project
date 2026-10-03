package com.demo.sipe.configuracao.application.port.out;

import java.util.Optional;

import com.demo.sipe.configuracao.domain.model.Configuracao;

public interface ConfiguracaoRepositoryPort {

    Optional<Configuracao> buscar();

    boolean existe();

    Configuracao salvar(Configuracao configuracao);
}
