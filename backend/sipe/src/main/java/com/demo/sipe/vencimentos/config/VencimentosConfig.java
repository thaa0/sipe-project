package com.demo.sipe.vencimentos.config;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

import com.demo.sipe.vencimentos.application.port.in.ExecutarAlertasVencimentoUseCase;
import com.demo.sipe.vencimentos.application.port.out.AlertaVencimentoRepositoryPort;
import com.demo.sipe.vencimentos.application.port.out.AntecedenciaAlertaPort;
import com.demo.sipe.vencimentos.application.port.out.AvisoAlertasPort;
import com.demo.sipe.vencimentos.application.port.out.ExtintoresVencimentoPort;
import com.demo.sipe.vencimentos.application.service.ExecutarAlertasVencimentoService;

/**
 * Configuração do módulo vencimentos: liga o caso de uso às implementações e habilita o agendamento (@Scheduled).
 */
@Configuration(proxyBeanMethods = false)
@EnableScheduling
public class VencimentosConfig {

    @Bean
    ExecutarAlertasVencimentoUseCase executarAlertasVencimentoUseCase(ExtintoresVencimentoPort extintores,
            AntecedenciaAlertaPort antecedencia, AlertaVencimentoRepositoryPort alertas, AvisoAlertasPort aviso,
            Clock relogio, ZoneId fusoHorario) {
        return new ExecutarAlertasVencimentoService(extintores, antecedencia, alertas, aviso, relogio, fusoHorario);
    }
}
