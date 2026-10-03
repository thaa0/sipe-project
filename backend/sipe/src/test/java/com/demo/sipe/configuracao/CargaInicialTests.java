package com.demo.sipe.configuracao;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.demo.sipe.TesteIntegracao;
import com.demo.sipe.usuarios.Perfil;
import com.demo.sipe.usuarios.Usuario;
import com.demo.sipe.usuarios.UsuarioRepository;

@TesteIntegracao
class CargaInicialTests {

	@Autowired
	private CargaInicial cargaInicial;

	@Autowired
	private UsuarioRepository usuarioRepository;

	@Autowired
	private ConfiguracaoRepository configuracaoRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Test
	void subidaCriaAdminAtivoComSenhaEmHashEConfiguracao() {
		assertThat(usuarioRepository.countByPerfil(Perfil.ADMIN)).isEqualTo(1);
		Usuario admin = usuarioRepository.findAll().stream()
				.filter(u -> u.getPerfil() == Perfil.ADMIN)
				.findFirst().orElseThrow();
		assertThat(admin.isAtivo()).isTrue();
		assertThat(admin.getNome()).isEqualTo("Admin Teste");
		assertThat(admin.getEmail()).isEqualTo("admin@teste.ifba.edu.br");
		assertThat(admin.getSenhaHash()).isNotEqualTo("senha-teste-123").startsWith("$2");
		assertThat(passwordEncoder.matches("senha-teste-123", admin.getSenhaHash())).isTrue();

		Configuracao configuracao = configuracaoRepository.findById(Configuracao.ID_UNICO).orElseThrow();
		assertThat(configuracao.getDiasAntecedenciaAlerta()).isEqualTo(15);
		assertThat(configuracao.getAtualizadoEm()).isNotNull();
	}

	@Test
	void novaExecucaoNaoDuplicaAdminNemConfiguracao() {
		cargaInicial.executar();
		cargaInicial.executar();

		assertThat(usuarioRepository.countByPerfil(Perfil.ADMIN)).isEqualTo(1);
		assertThat(configuracaoRepository.count()).isEqualTo(1);
	}
}
