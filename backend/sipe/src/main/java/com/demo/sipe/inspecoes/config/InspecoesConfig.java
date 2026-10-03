package com.demo.sipe.inspecoes.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.demo.sipe.inspecoes.application.port.in.ConsultarContextoInspecaoUseCase;
import com.demo.sipe.inspecoes.application.port.out.ChecklistInspecaoPort;
import com.demo.sipe.inspecoes.application.port.out.ExtintoresInspecaoPort;
import com.demo.sipe.inspecoes.application.service.ConsultarContextoInspecaoService;

/**
 * Configuração do módulo inspecoes: liga os casos de uso (ports de entrada) às implementações.
 */
@Configuration(proxyBeanMethods = false)
public class InspecoesConfig {

    @Bean
    ConsultarContextoInspecaoUseCase consultarContextoInspecaoUseCase(ExtintoresInspecaoPort extintores,
            ChecklistInspecaoPort checklist) {
        return new ConsultarContextoInspecaoService(extintores, checklist);
    }
}
