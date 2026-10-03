package com.demo.sipe.usuarios.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.demo.sipe.usuarios.application.port.in.CadastrarUsuarioUseCase.NovoUsuarioComando;
import com.demo.sipe.usuarios.application.port.in.Solicitante;
import com.demo.sipe.usuarios.application.port.out.CodificadorSenhaPort;
import com.demo.sipe.usuarios.application.port.out.UsuarioRepositoryPort;
import com.demo.sipe.usuarios.domain.exception.DadosUsuarioInvalidosException;
import com.demo.sipe.usuarios.domain.exception.EmailJaCadastradoException;
import com.demo.sipe.usuarios.domain.exception.GestaoDePerfilNaoPermitidaException;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.demo.sipe.usuarios.domain.model.RegrasCadastroUsuario;
import com.demo.sipe.usuarios.domain.model.Usuario;

class CadastrarUsuarioServiceTests {

	private final UsuarioRepositoryPort repositorio = mock(UsuarioRepositoryPort.class);
	private final CodificadorSenhaPort codificador = mock(CodificadorSenhaPort.class);
	private final CadastrarUsuarioService servico = new CadastrarUsuarioService(repositorio, codificador,
			new RegrasCadastroUsuario(8), Clock.fixed(Instant.parse("2026-10-02T12:00:00Z"), ZoneOffset.UTC));

	private final Solicitante admin = new Solicitante(UUID.randomUUID(), Perfil.ADMIN);

	@Test
	void adminCadastraGestorAtivoComEmailNormalizadoESenhaEmHash() {
		when(codificador.codificar("senha-forte")).thenReturn("hash");
		when(repositorio.salvar(any())).thenAnswer(i -> i.getArgument(0));

		Usuario gestor = servico.cadastrar(comando(" Gestor Um ", " Gestor@IFBA.edu.br ", Perfil.GESTOR, admin));

		assertThat(gestor.getNome()).isEqualTo("Gestor Um");
		assertThat(gestor.getEmail()).isEqualTo("gestor@ifba.edu.br");
		assertThat(gestor.getSenhaHash()).isEqualTo("hash");
		assertThat(gestor.getPerfil()).isEqualTo(Perfil.GESTOR);
		assertThat(gestor.isAtivo()).isTrue();
	}

	@Test
	void gestorCadastraInspetor() {
		when(codificador.codificar(any())).thenReturn("hash");
		when(repositorio.salvar(any())).thenAnswer(i -> i.getArgument(0));
		Solicitante gestor = new Solicitante(UUID.randomUUID(), Perfil.GESTOR);

		assertThat(servico.cadastrar(comando("Ivo", "ivo@ifba.edu.br", Perfil.INSPETOR, gestor)).getPerfil())
				.isEqualTo(Perfil.INSPETOR);
	}

	@Test
	void perfilForaDaHierarquiaENegado() {
		assertThatThrownBy(() -> servico.cadastrar(comando("Ana", "a@ifba.edu.br", Perfil.INSPETOR, admin)))
				.isInstanceOf(GestaoDePerfilNaoPermitidaException.class);
		verify(repositorio, never()).salvar(any());
	}

	@Test
	void dadosInvalidosNaoGravam() {
		assertThatThrownBy(() -> servico.cadastrar(comando("", "x", Perfil.GESTOR, admin)))
				.isInstanceOf(DadosUsuarioInvalidosException.class);
		verify(repositorio, never()).salvar(any());
	}

	@Test
	void emailExistenteEConflito() {
		when(repositorio.existePorEmail("ja@ifba.edu.br")).thenReturn(true);

		assertThatThrownBy(() -> servico.cadastrar(comando("Ana", "JA@ifba.edu.br", Perfil.GESTOR, admin)))
				.isInstanceOf(EmailJaCadastradoException.class);
		verify(codificador, never()).codificar(any());
	}

	private static NovoUsuarioComando comando(String nome, String email, Perfil perfil, Solicitante solicitante) {
		return new NovoUsuarioComando(nome, email, "senha-forte", perfil, solicitante);
	}
}
