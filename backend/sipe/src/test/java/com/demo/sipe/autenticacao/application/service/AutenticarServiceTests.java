package com.demo.sipe.autenticacao.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.demo.sipe.autenticacao.application.port.out.TokenPort;
import com.demo.sipe.autenticacao.application.port.out.UsuarioAutenticavelPort;
import com.demo.sipe.autenticacao.application.port.out.VerificadorSenhaPort;
import com.demo.sipe.autenticacao.domain.exception.CredenciaisInvalidasException;
import com.demo.sipe.autenticacao.domain.model.Sessao;
import com.demo.sipe.autenticacao.domain.model.UsuarioAutenticavel;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;

class AutenticarServiceTests {

	private final UsuarioAutenticavelPort usuarios = mock(UsuarioAutenticavelPort.class);
	private final VerificadorSenhaPort verificadorSenha = mock(VerificadorSenhaPort.class);
	private final TokenPort tokens = mock(TokenPort.class);
	private final AutenticarService servico = new AutenticarService(usuarios, verificadorSenha, tokens);

	@Test
	void credenciaisCorretasDeUsuarioAtivoGeramSessao() {
		UsuarioAutenticavel usuario = usuario(true);
		when(usuarios.buscarPorEmail("a@ifba.edu.br")).thenReturn(Optional.of(usuario));
		when(verificadorSenha.confere("senha", "hash")).thenReturn(true);
		when(tokens.gerarAccessToken(usuario)).thenReturn("access");
		when(tokens.gerarRefreshToken(usuario)).thenReturn("refresh");

		Sessao sessao = servico.autenticar("a@ifba.edu.br", "senha");

		assertThat(sessao.tokens().accessToken()).isEqualTo("access");
		assertThat(sessao.tokens().refreshToken()).isEqualTo("refresh");
		assertThat(sessao.usuario()).isEqualTo(usuario);
	}

	@Test
	void senhaErradaRecusa() {
		when(usuarios.buscarPorEmail(any())).thenReturn(Optional.of(usuario(true)));
		when(verificadorSenha.confere("errada", "hash")).thenReturn(false);

		assertThatThrownBy(() -> servico.autenticar("a@ifba.edu.br", "errada"))
				.isInstanceOf(CredenciaisInvalidasException.class);
		verify(tokens, never()).gerarAccessToken(any());
	}

	@Test
	void emailInexistenteAindaConfereSenhaERecusa() {
		when(usuarios.buscarPorEmail(any())).thenReturn(Optional.empty());

		assertThatThrownBy(() -> servico.autenticar("x@ifba.edu.br", "senha"))
				.isInstanceOf(CredenciaisInvalidasException.class);
		verify(verificadorSenha).confere(any(), isNull());
	}

	@Test
	void usuarioInativoComSenhaCertaRecusa() {
		when(usuarios.buscarPorEmail(any())).thenReturn(Optional.of(usuario(false)));
		when(verificadorSenha.confere("senha", "hash")).thenReturn(true);

		assertThatThrownBy(() -> servico.autenticar("a@ifba.edu.br", "senha"))
				.isInstanceOf(CredenciaisInvalidasException.class);
	}

	private static UsuarioAutenticavel usuario(boolean ativo) {
		return new UsuarioAutenticavel(UUID.randomUUID(), "Ana", "a@ifba.edu.br", "hash", Perfil.GESTOR, ativo);
	}
}
