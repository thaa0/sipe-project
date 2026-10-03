package com.demo.sipe.usuarios.config;

import java.time.Clock;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.demo.sipe.usuarios.application.port.in.AlterarSituacaoUsuarioUseCase;
import com.demo.sipe.usuarios.application.port.in.CadastrarUsuarioUseCase;
import com.demo.sipe.usuarios.application.port.in.ConsultarUsuarioUseCase;
import com.demo.sipe.usuarios.application.port.in.CriarAdminInicialUseCase;
import com.demo.sipe.usuarios.application.port.in.ListarUsuariosUseCase;
import com.demo.sipe.usuarios.application.port.out.CodificadorSenhaPort;
import com.demo.sipe.usuarios.application.port.out.UsuarioRepositoryPort;
import com.demo.sipe.usuarios.application.service.AlterarSituacaoUsuarioService;
import com.demo.sipe.usuarios.application.service.CadastrarUsuarioService;
import com.demo.sipe.usuarios.application.service.ConsultarUsuarioService;
import com.demo.sipe.usuarios.application.service.CriarAdminInicialService;
import com.demo.sipe.usuarios.application.service.ListarUsuariosService;
import com.demo.sipe.usuarios.domain.model.RegrasCadastroUsuario;

/**
 * Configuração do módulo usuarios: liga os casos de uso (ports de entrada) às implementações.
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(UsuariosProperties.class)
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

    @Bean
    CadastrarUsuarioUseCase cadastrarUsuarioUseCase(UsuarioRepositoryPort usuarioRepository,
            CodificadorSenhaPort codificadorSenha, UsuariosProperties propriedades, Clock relogio) {
        return new CadastrarUsuarioService(usuarioRepository, codificadorSenha,
                new RegrasCadastroUsuario(propriedades.senhaTamanhoMinimo()), relogio);
    }

    @Bean
    ListarUsuariosUseCase listarUsuariosUseCase(UsuarioRepositoryPort usuarioRepository) {
        return new ListarUsuariosService(usuarioRepository);
    }

    @Bean
    AlterarSituacaoUsuarioUseCase alterarSituacaoUsuarioUseCase(UsuarioRepositoryPort usuarioRepository) {
        return new AlterarSituacaoUsuarioService(usuarioRepository);
    }
}
