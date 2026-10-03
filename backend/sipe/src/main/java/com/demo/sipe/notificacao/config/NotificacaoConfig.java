package com.demo.sipe.notificacao.config;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

import com.demo.sipe.notificacao.application.port.in.EnviarEmailTesteUseCase;
import com.demo.sipe.notificacao.application.port.in.NotificarAlertasVencimentoUseCase;
import com.demo.sipe.notificacao.application.port.in.NotificarInspecaoNaoRegistradaUseCase;
import com.demo.sipe.notificacao.application.port.in.NotificarOcorrenciaUseCase;
import com.demo.sipe.notificacao.application.port.out.EnvioEmailPort;
import com.demo.sipe.notificacao.application.port.out.ExtintoresNotificacaoPort;
import com.demo.sipe.notificacao.application.port.out.UsuariosNotificacaoPort;
import com.demo.sipe.notificacao.application.service.EnviarEmailTesteService;
import com.demo.sipe.notificacao.application.service.NotificarAlertasVencimentoService;
import com.demo.sipe.notificacao.application.service.NotificarInspecaoNaoRegistradaService;
import com.demo.sipe.notificacao.application.service.NotificarOcorrenciaService;

/**
 * Configuração do módulo notificacao: liga os casos de uso às implementações. Habilita @Async para os avisos que
 * não devem atrasar a resposta da API (executor padrão do Spring Boot).
 */
@Configuration(proxyBeanMethods = false)
@EnableAsync
public class NotificacaoConfig {

    @Bean
    NotificarOcorrenciaUseCase notificarOcorrenciaUseCase(UsuariosNotificacaoPort usuarios,
            ExtintoresNotificacaoPort extintores, EnvioEmailPort envio, ZoneId fusoHorario) {
        return new NotificarOcorrenciaService(usuarios, extintores, envio, fusoHorario);
    }

    @Bean
    NotificarAlertasVencimentoUseCase notificarAlertasVencimentoUseCase(UsuariosNotificacaoPort usuarios,
            EnvioEmailPort envio) {
        return new NotificarAlertasVencimentoService(usuarios, envio);
    }

    @Bean
    NotificarInspecaoNaoRegistradaUseCase notificarInspecaoNaoRegistradaUseCase(UsuariosNotificacaoPort usuarios,
            EnvioEmailPort envio, ZoneId fusoHorario) {
        return new NotificarInspecaoNaoRegistradaService(usuarios, envio, fusoHorario);
    }

    @Bean
    EnviarEmailTesteUseCase enviarEmailTesteUseCase(UsuariosNotificacaoPort usuarios, EnvioEmailPort envio,
            Clock relogio, ZoneId fusoHorario) {
        return new EnviarEmailTesteService(usuarios, envio, relogio, fusoHorario);
    }
}
