package com.demo.sipe.ocorrencias.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.demo.sipe.ocorrencias.application.port.in.RegistrarOcorrenciaUseCase;
import com.demo.sipe.ocorrencias.application.port.out.EventosOcorrenciaPort;
import com.demo.sipe.ocorrencias.application.port.out.ExtintoresOcorrenciaPort;
import com.demo.sipe.ocorrencias.application.port.out.OcorrenciaRepositoryPort;
import com.demo.sipe.ocorrencias.application.service.RegistrarOcorrenciaService;

/**
 * Configuração do módulo ocorrencias: liga os casos de uso (ports de entrada) às implementações.
 */
@Configuration(proxyBeanMethods = false)
public class OcorrenciasConfig {

    @Bean
    RegistrarOcorrenciaUseCase registrarOcorrenciaUseCase(OcorrenciaRepositoryPort ocorrencias,
            ExtintoresOcorrenciaPort extintores, EventosOcorrenciaPort eventos, Clock relogio) {
        return new RegistrarOcorrenciaService(ocorrencias, extintores, eventos, relogio);
    }
}
