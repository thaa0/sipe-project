package com.demo.sipe.configuracao.application.service;

import java.time.Clock;
import java.time.OffsetDateTime;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.configuracao.application.port.in.AtualizarConfiguracaoUseCase;
import com.demo.sipe.configuracao.application.port.in.ConsultarConfiguracaoUseCase;
import com.demo.sipe.configuracao.application.port.out.ConfiguracaoRepositoryPort;
import com.demo.sipe.configuracao.domain.model.Configuracao;

public class AtualizarConfiguracaoService implements AtualizarConfiguracaoUseCase {

    private final ConsultarConfiguracaoUseCase consultarConfiguracao;
    private final ConfiguracaoRepositoryPort configuracaoRepository;
    private final Clock relogio;

    public AtualizarConfiguracaoService(ConsultarConfiguracaoUseCase consultarConfiguracao,
            ConfiguracaoRepositoryPort configuracaoRepository, Clock relogio) {
        this.consultarConfiguracao = consultarConfiguracao;
        this.configuracaoRepository = configuracaoRepository;
        this.relogio = relogio;
    }

    @Override
    @Transactional
    public Configuracao atualizar(AtualizarConfiguracaoComando comando) {
        Configuracao configuracao = consultarConfiguracao.consultar();
        configuracao.alterar(comando.frequenciaInspecaoDias(), comando.diasAntecedenciaAlerta(),
                OffsetDateTime.now(relogio));
        return configuracaoRepository.salvar(configuracao);
    }
}
