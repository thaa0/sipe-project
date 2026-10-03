package com.demo.sipe.autenticacao.config;

import java.time.Clock;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.demo.sipe.autenticacao.adapter.out.jwt.JwtProperties;
import com.demo.sipe.autenticacao.adapter.out.jwt.JwtTokenAdapter;
import com.demo.sipe.autenticacao.application.port.in.AutenticarUseCase;
import com.demo.sipe.autenticacao.application.port.in.AutorizarUseCase;
import com.demo.sipe.autenticacao.application.port.in.ConsultarUsuarioLogadoUseCase;
import com.demo.sipe.autenticacao.application.port.in.RenovarSessaoUseCase;
import com.demo.sipe.autenticacao.application.port.in.ValidarAccessTokenUseCase;
import com.demo.sipe.autenticacao.application.port.out.TokenPort;
import com.demo.sipe.autenticacao.application.port.out.UsuarioAutenticavelPort;
import com.demo.sipe.autenticacao.application.port.out.VerificadorSenhaPort;
import com.demo.sipe.autenticacao.application.service.AutenticarService;
import com.demo.sipe.autenticacao.application.service.AutorizarService;
import com.demo.sipe.autenticacao.application.service.ConsultarUsuarioLogadoService;
import com.demo.sipe.autenticacao.application.service.RenovarSessaoService;
import com.demo.sipe.autenticacao.application.service.ValidarAccessTokenService;

/**
 * Configuração do módulo autenticacao: liga os casos de uso (ports de entrada) e o port de token às implementações.
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(JwtProperties.class)
public class AutenticacaoConfig {

    @Bean
    TokenPort tokenPort(JwtProperties propriedades, Clock relogio) {
        return new JwtTokenAdapter(propriedades, relogio);
    }

    @Bean
    AutenticarUseCase autenticarUseCase(UsuarioAutenticavelPort usuarios, VerificadorSenhaPort verificadorSenha,
            TokenPort tokens) {
        return new AutenticarService(usuarios, verificadorSenha, tokens);
    }

    @Bean
    ConsultarUsuarioLogadoUseCase consultarUsuarioLogadoUseCase(UsuarioAutenticavelPort usuarios) {
        return new ConsultarUsuarioLogadoService(usuarios);
    }

    @Bean
    RenovarSessaoUseCase renovarSessaoUseCase(TokenPort tokens, ConsultarUsuarioLogadoUseCase consultarUsuarioLogado) {
        return new RenovarSessaoService(tokens, consultarUsuarioLogado);
    }

    @Bean
    AutorizarUseCase autorizarUseCase() {
        return new AutorizarService();
    }

    @Bean
    ValidarAccessTokenUseCase validarAccessTokenUseCase(TokenPort tokens) {
        return new ValidarAccessTokenService(tokens);
    }
}
