package com.demo.sipe.qretiquetas.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.demo.sipe.qretiquetas.application.port.in.GerarQrCodeUseCase;
import com.demo.sipe.qretiquetas.application.port.out.ExtintorCadastradoPort;
import com.demo.sipe.qretiquetas.application.port.out.GeradorQrCodePort;
import com.demo.sipe.qretiquetas.application.service.GerarQrCodeService;

/**
 * Configuração do módulo qretiquetas: liga os casos de uso (ports de entrada) às implementações.
 */
@Configuration(proxyBeanMethods = false)
public class QrEtiquetasConfig {

    @Bean
    GerarQrCodeUseCase gerarQrCodeUseCase(ExtintorCadastradoPort extintores, GeradorQrCodePort gerador) {
        return new GerarQrCodeService(extintores, gerador);
    }
}
