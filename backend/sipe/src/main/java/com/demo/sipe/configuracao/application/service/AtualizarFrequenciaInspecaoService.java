package com.demo.sipe.configuracao.application.service;

import java.time.Clock;
import java.time.OffsetDateTime;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.configuracao.application.port.in.AtualizarFrequenciaInspecaoUseCase;
import com.demo.sipe.configuracao.application.port.in.ConsultarConfiguracaoUseCase;
import com.demo.sipe.configuracao.application.port.out.ConfiguracaoRepositoryPort;
import com.demo.sipe.configuracao.domain.model.Configuracao;

public class AtualizarFrequenciaInspecaoService implements AtualizarFrequenciaInspecaoUseCase {

    private final ConsultarConfiguracaoUseCase consultarConfiguracao;
    private final ConfiguracaoRepositoryPort configuracaoRepository;
    private final Clock relogio;

    public AtualizarFrequenciaInspecaoService(ConsultarConfiguracaoUseCase consultarConfiguracao,
            ConfiguracaoRepositoryPort configuracaoRepository, Clock relogio) {
        this.consultarConfiguracao = consultarConfiguracao;
        this.configuracaoRepository = configuracaoRepository;
        this.relogio = relogio;
    }

    @Override
    @Transactional
    public Configuracao atualizar(Integer frequenciaInspecaoDias) {
        Configuracao configuracao = consultarConfiguracao.consultar();
        configuracao.alterarFrequenciaInspecao(frequenciaInspecaoDias, OffsetDateTime.now(relogio));
        return configuracaoRepository.salvar(configuracao);
    }
}
