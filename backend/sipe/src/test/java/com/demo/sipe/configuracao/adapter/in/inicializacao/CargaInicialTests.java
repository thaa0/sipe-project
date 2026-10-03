package com.demo.sipe.configuracao.adapter.in.inicializacao;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.demo.sipe.TesteIntegracao;
import com.demo.sipe.configuracao.application.port.in.ConsultarConfiguracaoUseCase;
import com.demo.sipe.configuracao.application.port.in.ExecutarCargaInicialUseCase;
import com.demo.sipe.usuarios.application.port.in.ConsultarUsuarioUseCase;
import com.demo.sipe.usuarios.application.port.out.UsuarioRepositoryPort;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.demo.sipe.usuarios.domain.model.Usuario;

@TesteIntegracao
class CargaInicialTests {

	@Autowired
	private ExecutarCargaInicialUseCase cargaInicial;

	@Autowired
	private ConsultarUsuarioUseCase consultarUsuario;

	@Autowired
	private UsuarioRepositoryPort usuarioRepository;

	@Autowired
	private ConsultarConfiguracaoUseCase consultarConfiguracao;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Test
	void subidaCriaAdminAtivoComSenhaEmHashEConfiguracao() {
		assertThat(usuarioRepository.contarPorPerfil(Perfil.ADMIN)).isEqualTo(1);
		Usuario admin = consultarUsuario.buscarPorEmail("admin@teste.ifba.edu.br").orElseThrow();
		assertThat(admin.getPerfil()).isEqualTo(Perfil.ADMIN);
		assertThat(admin.isAtivo()).isTrue();
		assertThat(admin.getNome()).isEqualTo("Admin Teste");
		assertThat(admin.getSenhaHash()).isNotEqualTo("senha-teste-123").startsWith("$2");
		assertThat(passwordEncoder.matches("senha-teste-123", admin.getSenhaHash())).isTrue();

		assertThat(consultarConfiguracao.consultar().getDiasAntecedenciaAlerta()).isEqualTo(15);
	}

	@Test
	void novaExecucaoNaoDuplicaAdminNemConfiguracao() {
		cargaInicial.executar();
		cargaInicial.executar();

		assertThat(usuarioRepository.contarPorPerfil(Perfil.ADMIN)).isEqualTo(1);
		assertThat(consultarConfiguracao.consultar()).isNotNull();
	}
}
