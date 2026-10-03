package com.demo.sipe.configuracao.application.service;

import java.time.Clock;
import java.time.OffsetDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.configuracao.application.port.in.ExecutarCargaInicialUseCase;
import com.demo.sipe.configuracao.application.port.out.AdminInicialPort;
import com.demo.sipe.configuracao.application.port.out.ConfiguracaoRepositoryPort;
import com.demo.sipe.configuracao.application.port.out.DadosConfiguracaoInicial;
import com.demo.sipe.configuracao.application.port.out.FonteCargaInicialPort;
import com.demo.sipe.configuracao.application.port.out.FonteCargaInicialPort.ValoresCargaInicial;
import com.demo.sipe.configuracao.domain.model.Configuracao;

/**
 * Carga inicial idempotente: só pede à fonte os valores do que ainda precisa ser criado.
 */
public class CargaInicialService implements ExecutarCargaInicialUseCase {

    private static final Logger log = LoggerFactory.getLogger(CargaInicialService.class);

    private final AdminInicialPort adminInicial;
    private final ConfiguracaoRepositoryPort configuracaoRepository;
    private final FonteCargaInicialPort fonte;
    private final Clock relogio;

    public CargaInicialService(AdminInicialPort adminInicial, ConfiguracaoRepositoryPort configuracaoRepository,
            FonteCargaInicialPort fonte, Clock relogio) {
        this.adminInicial = adminInicial;
        this.configuracaoRepository = configuracaoRepository;
        this.fonte = fonte;
        this.relogio = relogio;
    }

    @Override
    @Transactional
    public void executar() {
        boolean precisaAdmin = !adminInicial.existeAdmin();
        boolean precisaConfiguracao = !configuracaoRepository.existe();
        if (!precisaAdmin && !precisaConfiguracao) {
            log.debug("Carga inicial: Admin e configuração já existem; nada a fazer.");
            return;
        }

        ValoresCargaInicial valores = fonte.ler(precisaAdmin, precisaConfiguracao);
        if (precisaAdmin) {
            adminInicial.criarAdmin(valores.admin());
            log.info("Carga inicial: Admin inicial criado.");
        }
        if (precisaConfiguracao) {
            DadosConfiguracaoInicial dados = valores.configuracao();
            configuracaoRepository.salvar(Configuracao.inicial(dados.frequenciaInspecaoDias(),
                    dados.diasAntecedenciaAlerta(), OffsetDateTime.now(relogio)));
            log.info("Carga inicial: configuração da instância criada.");
        }
    }
}
