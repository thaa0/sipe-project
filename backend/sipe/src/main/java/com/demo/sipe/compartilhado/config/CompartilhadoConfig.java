package com.demo.sipe.compartilhado.config;

import java.time.Clock;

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

    @Bean
    EscritorErroHttp escritorErroHttp(JsonMapper jsonMapper) {
        return new EscritorErroHttp(jsonMapper);
    }
}
