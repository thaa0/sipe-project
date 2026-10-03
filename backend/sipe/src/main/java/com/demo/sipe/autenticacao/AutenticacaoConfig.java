package com.demo.sipe.autenticacao;

import java.time.Clock;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.demo.sipe.compartilhado.erro.EscritorErroHttp;
import com.demo.sipe.compartilhado.erro.ErroResposta;

/**
 * Configuração do módulo autenticacao: cadeia de segurança stateless com JWT no cabeçalho Authorization.
 */
@Configuration(proxyBeanMethods = false)
@EnableMethodSecurity
@EnableConfigurationProperties(JwtProperties.class)
public class AutenticacaoConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    Clock relogio() {
        return Clock.systemUTC();
    }

    @Bean
    SecurityFilterChain cadeiaSeguranca(HttpSecurity http, JwtService jwtService, EscritorErroHttp escritorErro)
            throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .httpBasic(basic -> basic.disable())
                .formLogin(form -> form.disable())
                .logout(logout -> logout.disable())
                .sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/api/v1/saude", "/actuator/health").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/login", "/api/v1/auth/refresh").permitAll()
                        .requestMatchers("/error").permitAll()
                        .anyRequest().authenticated())
                .addFilterBefore(new JwtAutenticacaoFiltro(jwtService, escritorErro),
                        UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(excecoes -> excecoes
                        .authenticationEntryPoint((req, resp, ex) -> escritorErro.escrever(resp,
                                HttpStatus.UNAUTHORIZED,
                                ErroResposta.de("NAO_AUTENTICADO", "Autenticação necessária.")))
                        .accessDeniedHandler((req, resp, ex) -> escritorErro.escrever(resp,
                                HttpStatus.FORBIDDEN,
                                ErroResposta.de("ACESSO_NEGADO", "Você não tem permissão para acessar este recurso."))))
                .build();
    }
}
