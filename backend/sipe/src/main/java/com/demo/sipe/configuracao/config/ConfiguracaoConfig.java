package com.demo.sipe.configuracao.config;

import java.time.Clock;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.demo.sipe.configuracao.adapter.out.ambiente.CargaInicialProperties;
import com.demo.sipe.configuracao.application.port.in.AtualizarFrequenciaInspecaoUseCase;
import com.demo.sipe.configuracao.application.port.in.AtualizarRegraVencimentoUseCase;
import com.demo.sipe.configuracao.application.port.in.ConsultarRegrasVencimentoUseCase;
import com.demo.sipe.configuracao.application.port.in.ConsultarConfiguracaoUseCase;
import com.demo.sipe.configuracao.application.port.in.ExecutarCargaInicialUseCase;
import com.demo.sipe.configuracao.application.port.out.AdminInicialPort;
import com.demo.sipe.configuracao.application.port.out.ConfiguracaoRepositoryPort;
import com.demo.sipe.configuracao.application.port.out.FonteCargaInicialPort;
import com.demo.sipe.configuracao.application.port.out.RegraVencimentoRepositoryPort;
import com.demo.sipe.configuracao.application.service.AtualizarFrequenciaInspecaoService;
import com.demo.sipe.configuracao.application.service.AtualizarRegraVencimentoService;
import com.demo.sipe.configuracao.application.service.CargaInicialService;
import com.demo.sipe.configuracao.application.service.ConsultarConfiguracaoService;
import com.demo.sipe.configuracao.application.service.ConsultarRegrasVencimentoService;

/**
 * Configuração do módulo configuracao: liga os casos de uso (ports de entrada) às implementações.
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(CargaInicialProperties.class)
public class ConfiguracaoConfig {

    @Bean
    ConsultarConfiguracaoUseCase consultarConfiguracaoUseCase(ConfiguracaoRepositoryPort configuracaoRepository) {
        return new ConsultarConfiguracaoService(configuracaoRepository);
    }

    @Bean
    AtualizarFrequenciaInspecaoUseCase atualizarFrequenciaInspecaoUseCase(
            ConsultarConfiguracaoUseCase consultarConfiguracao, ConfiguracaoRepositoryPort configuracaoRepository,
            Clock relogio) {
        return new AtualizarFrequenciaInspecaoService(consultarConfiguracao, configuracaoRepository, relogio);
    }

    @Bean
    ExecutarCargaInicialUseCase executarCargaInicialUseCase(AdminInicialPort adminInicial,
            ConfiguracaoRepositoryPort configuracaoRepository, FonteCargaInicialPort fonte, Clock relogio) {
        return new CargaInicialService(adminInicial, configuracaoRepository, fonte, relogio);
    }

    @Bean
    ConsultarRegrasVencimentoUseCase consultarRegrasVencimentoUseCase(RegraVencimentoRepositoryPort regras) {
        return new ConsultarRegrasVencimentoService(regras);
    }

    @Bean
    AtualizarRegraVencimentoUseCase atualizarRegraVencimentoUseCase(RegraVencimentoRepositoryPort regras) {
        return new AtualizarRegraVencimentoService(regras);
    }
}
