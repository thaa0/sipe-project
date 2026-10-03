package com.demo.sipe.usuarios.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.demo.sipe.usuarios.application.port.in.ConsultarUsuarioUseCase;
import com.demo.sipe.usuarios.application.port.in.CriarAdminInicialUseCase;
import com.demo.sipe.usuarios.application.port.out.CodificadorSenhaPort;
import com.demo.sipe.usuarios.application.port.out.UsuarioRepositoryPort;
import com.demo.sipe.usuarios.application.service.ConsultarUsuarioService;
import com.demo.sipe.usuarios.application.service.CriarAdminInicialService;

/**
 * Configuração do módulo usuarios: liga os casos de uso (ports de entrada) às implementações.
 */
@Configuration(proxyBeanMethods = false)
public class UsuariosConfig {

    @Bean
    ConsultarUsuarioUseCase consultarUsuarioUseCase(UsuarioRepositoryPort usuarioRepository) {
        return new ConsultarUsuarioService(usuarioRepository);
    }

    @Bean
    CriarAdminInicialUseCase criarAdminInicialUseCase(UsuarioRepositoryPort usuarioRepository,
            CodificadorSenhaPort codificadorSenha, Clock relogio) {
        return new CriarAdminInicialService(usuarioRepository, codificadorSenha, relogio);
    }
}
