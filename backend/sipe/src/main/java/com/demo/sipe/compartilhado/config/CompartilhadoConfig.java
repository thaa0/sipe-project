package com.demo.sipe.compartilhado.config;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.demo.sipe.compartilhado.adapter.in.web.erro.EscritorErroHttp;

import tools.jackson.databind.json.JsonMapper;

/**
 * Beans de infraestrutura compartilhados pelos módulos.
 */
@Configuration(proxyBeanMethods = false)
public class CompartilhadoConfig {

    @Bean
    Clock relogio() {
        return Clock.systemUTC();
    }

    /** Fuso do campus, usado para saber que dia é "hoje" (a API grava instantes em UTC). */
    @Bean
    ZoneId fusoHorario(@Value("${sipe.fuso-horario:America/Bahia}") String fuso) {
        return ZoneId.of(fuso);
    }

    @Bean
    EscritorErroHttp escritorErroHttp(JsonMapper jsonMapper) {
        return new EscritorErroHttp(jsonMapper);
    }
}
