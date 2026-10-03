package com.demo.sipe.autenticacao;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.demo.sipe.compartilhado.erro.ErroResposta;

import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.json.JsonMapper;

/**
 * Configuração do módulo autenticacao: cadeia de segurança stateless.
 * O login com token é implementado na SIPE-03; até lá, só as rotas públicas respondem.
 */
@Configuration(proxyBeanMethods = false)
@EnableMethodSecurity
public class AutenticacaoConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain cadeiaSeguranca(HttpSecurity http, JsonMapper jsonMapper) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .httpBasic(basic -> basic.disable())
                .formLogin(form -> form.disable())
                .logout(logout -> logout.disable())
                .sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/api/v1/saude", "/actuator/health").permitAll()
                        .requestMatchers("/error").permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(excecoes -> excecoes
                        .authenticationEntryPoint((req, resp, ex) -> escreverErro(resp, jsonMapper,
                                HttpStatus.UNAUTHORIZED,
                                ErroResposta.de("NAO_AUTENTICADO", "Autenticação necessária.")))
                        .accessDeniedHandler((req, resp, ex) -> escreverErro(resp, jsonMapper,
                                HttpStatus.FORBIDDEN,
                                ErroResposta.de("ACESSO_NEGADO", "Você não tem permissão para acessar este recurso."))))
                .build();
    }

    private static void escreverErro(HttpServletResponse resp, JsonMapper jsonMapper, HttpStatus status,
            ErroResposta corpo) throws java.io.IOException {
        resp.setStatus(status.value());
        resp.setCharacterEncoding("UTF-8");
        resp.setContentType(MediaType.APPLICATION_JSON_VALUE);
        jsonMapper.writeValue(resp.getOutputStream(), corpo);
    }
}
