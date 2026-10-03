package com.demo.sipe.inspecoes.config;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.demo.sipe.inspecoes.application.port.in.ConsultarContextoInspecaoUseCase;
import com.demo.sipe.inspecoes.application.port.in.ConsultarInspecoesUseCase;
import com.demo.sipe.inspecoes.application.port.in.RegistrarInspecaoUseCase;
import com.demo.sipe.inspecoes.application.port.in.SincronizarInspecaoUseCase;
import com.demo.sipe.inspecoes.application.port.out.AvisoNaoRegistradaPort;
import com.demo.sipe.inspecoes.application.port.out.ChecklistInspecaoPort;
import com.demo.sipe.inspecoes.application.port.out.ExtintoresInspecaoPort;
import com.demo.sipe.inspecoes.application.port.out.InspecaoRepositoryPort;
import com.demo.sipe.inspecoes.application.port.out.UsuariosInspecaoPort;
import com.demo.sipe.inspecoes.application.service.ConsultarContextoInspecaoService;
import com.demo.sipe.inspecoes.application.service.ConsultarInspecoesService;
import com.demo.sipe.inspecoes.application.service.RegistrarInspecaoService;
import com.demo.sipe.inspecoes.application.service.SincronizarInspecaoService;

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

    @Bean
    RegistrarInspecaoUseCase registrarInspecaoUseCase(ExtintoresInspecaoPort extintores, ChecklistInspecaoPort checklist,
            InspecaoRepositoryPort inspecoes, Clock relogio, ZoneId fusoHorario) {
        return new RegistrarInspecaoService(extintores, checklist, inspecoes, relogio, fusoHorario);
    }

    @Bean
    ConsultarInspecoesUseCase consultarInspecoesUseCase(InspecaoRepositoryPort inspecoes,
            ExtintoresInspecaoPort extintores, UsuariosInspecaoPort usuarios, ChecklistInspecaoPort checklist) {
        return new ConsultarInspecoesService(inspecoes, extintores, usuarios, checklist);
    }

    @Bean
    SincronizarInspecaoUseCase sincronizarInspecaoUseCase(ExtintoresInspecaoPort extintores,
            ChecklistInspecaoPort checklist, InspecaoRepositoryPort inspecoes, AvisoNaoRegistradaPort aviso,
            Clock relogio, ZoneId fusoHorario) {
        return new SincronizarInspecaoService(extintores, checklist, inspecoes, aviso, relogio, fusoHorario);
    }
}
