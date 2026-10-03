package com.demo.sipe.qretiquetas.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.demo.sipe.qretiquetas.application.port.in.GerarEtiquetasUseCase;
import com.demo.sipe.qretiquetas.application.port.in.GerarQrCodeUseCase;
import com.demo.sipe.qretiquetas.application.port.out.ExtintorCadastradoPort;
import com.demo.sipe.qretiquetas.application.port.out.ExtintoresParaEtiquetaPort;
import com.demo.sipe.qretiquetas.application.port.out.GeradorPdfEtiquetasPort;
import com.demo.sipe.qretiquetas.application.port.out.GeradorQrCodePort;
import com.demo.sipe.qretiquetas.application.service.GerarEtiquetasService;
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

    @Bean
    GerarEtiquetasUseCase gerarEtiquetasUseCase(ExtintoresParaEtiquetaPort extintores, GeradorQrCodePort geradorQr,
            GeradorPdfEtiquetasPort geradorPdf, @Value("${sipe.etiquetas.maximo-por-pdf:300}") int maximoPorPdf) {
        return new GerarEtiquetasService(extintores, geradorQr, geradorPdf, maximoPorPdf);
    }
}
