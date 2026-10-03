package com.demo.sipe.configuracao.config;

import java.time.Clock;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.util.unit.DataSize;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.demo.sipe.configuracao.adapter.out.ambiente.CargaInicialProperties;
import com.demo.sipe.configuracao.application.port.in.AtualizarConfiguracaoUseCase;
import com.demo.sipe.configuracao.application.port.in.AtualizarRegraVencimentoUseCase;
import com.demo.sipe.configuracao.application.port.in.ConsultarRegrasVencimentoUseCase;
import com.demo.sipe.configuracao.application.port.in.ConsultarConfiguracaoUseCase;
import com.demo.sipe.configuracao.application.port.in.ConsultarPlantaBaixaUseCase;
import com.demo.sipe.configuracao.application.port.in.EnviarPlantaBaixaUseCase;
import com.demo.sipe.configuracao.application.port.in.ExecutarCargaInicialUseCase;
import com.demo.sipe.configuracao.application.port.out.AdminInicialPort;
import com.demo.sipe.configuracao.application.port.out.ConfiguracaoRepositoryPort;
import com.demo.sipe.configuracao.application.port.out.FonteCargaInicialPort;
import com.demo.sipe.configuracao.application.port.out.PlantaBaixaRepositoryPort;
import com.demo.sipe.configuracao.application.port.out.RegraVencimentoRepositoryPort;
import com.demo.sipe.configuracao.application.service.AtualizarConfiguracaoService;
import com.demo.sipe.configuracao.application.service.AtualizarRegraVencimentoService;
import com.demo.sipe.configuracao.application.service.CargaInicialService;
import com.demo.sipe.configuracao.application.service.ConsultarConfiguracaoService;
import com.demo.sipe.configuracao.application.service.ConsultarPlantaBaixaService;
import com.demo.sipe.configuracao.application.service.EnviarPlantaBaixaService;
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
    AtualizarConfiguracaoUseCase atualizarConfiguracaoUseCase(
            ConsultarConfiguracaoUseCase consultarConfiguracao, ConfiguracaoRepositoryPort configuracaoRepository,
            Clock relogio) {
        return new AtualizarConfiguracaoService(consultarConfiguracao, configuracaoRepository, relogio);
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

    @Bean
    EnviarPlantaBaixaUseCase enviarPlantaBaixaUseCase(PlantaBaixaRepositoryPort plantas,
            @Value("${sipe.planta-baixa.tamanho-maximo:15MB}") DataSize tamanhoMaximo, Clock relogio) {
        return new EnviarPlantaBaixaService(plantas, tamanhoMaximo.toBytes(), relogio);
    }

    @Bean
    ConsultarPlantaBaixaUseCase consultarPlantaBaixaUseCase(PlantaBaixaRepositoryPort plantas) {
        return new ConsultarPlantaBaixaService(plantas);
    }
}
