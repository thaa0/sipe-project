package com.demo.sipe.configuracao.application.service;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.configuracao.application.port.in.ConsultarConfiguracaoUseCase;
import com.demo.sipe.configuracao.application.port.out.ConfiguracaoRepositoryPort;
import com.demo.sipe.configuracao.domain.model.Configuracao;

public class ConsultarConfiguracaoService implements ConsultarConfiguracaoUseCase {

    private final ConfiguracaoRepositoryPort configuracaoRepository;

    public ConsultarConfiguracaoService(ConfiguracaoRepositoryPort configuracaoRepository) {
        this.configuracaoRepository = configuracaoRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Configuracao consultar() {
        return configuracaoRepository.buscar()
                .orElseThrow(() -> new IllegalStateException("Configuração da instância não encontrada."));
    }
}
