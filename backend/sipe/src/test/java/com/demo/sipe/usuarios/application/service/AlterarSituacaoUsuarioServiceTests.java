package com.demo.sipe.usuarios.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.demo.sipe.usuarios.application.port.in.AlterarSituacaoUsuarioUseCase.AlterarSituacaoComando;
import com.demo.sipe.usuarios.application.port.in.Solicitante;
import com.demo.sipe.usuarios.application.port.out.UsuarioRepositoryPort;
import com.demo.sipe.usuarios.domain.exception.DadosUsuarioInvalidosException;
import com.demo.sipe.usuarios.domain.exception.GestaoDePerfilNaoPermitidaException;
import com.demo.sipe.usuarios.domain.exception.OperacaoNaoPermitidaException;
import com.demo.sipe.usuarios.domain.exception.UsuarioNaoEncontradoException;
import com.demo.sipe.usuarios.domain.model.Usuario;

class AlterarSituacaoUsuarioServiceTests {

	private final UsuarioRepositoryPort repositorio = mock(UsuarioRepositoryPort.class);
	private final AlterarSituacaoUsuarioService servico = new AlterarSituacaoUsuarioService(repositorio);

	private final Solicitante gestor = new Solicitante(UUID.randomUUID(), Perfil.GESTOR);
	private final Usuario inspetor = Usuario.novo("Ivo", "ivo@ifba.edu.br", "hash", Perfil.INSPETOR,
			OffsetDateTime.now());

	@Test
	void gestorDesativaInspetor() {
		when(repositorio.buscarPorId(inspetor.getId())).thenReturn(Optional.of(inspetor));
		when(repositorio.salvar(any())).thenAnswer(i -> i.getArgument(0));

		Usuario resultado = servico.alterar(comando(inspetor.getId(), Perfil.INSPETOR, false, gestor));

		assertThat(resultado.isAtivo()).isFalse();
		assertThat(resultado.getId()).isEqualTo(inspetor.getId());
	}

	@Test
	void mesmoEstadoNaoGravaDeNovo() {
		when(repositorio.buscarPorId(inspetor.getId())).thenReturn(Optional.of(inspetor));

		assertThat(servico.alterar(comando(inspetor.getId(), Perfil.INSPETOR, true, gestor)).isAtivo()).isTrue();
		verify(repositorio, never()).salvar(any());
	}

	@Test
	void naoAlteraASiMesmo() {
		Solicitante admin = new Solicitante(UUID.randomUUID(), Perfil.ADMIN);

		assertThatThrownBy(() -> servico.alterar(comando(admin.idUsuario(), Perfil.GESTOR, false, admin)))
				.isInstanceOf(OperacaoNaoPermitidaException.class);
	}

	@Test
	void foraDaHierarquiaENegado() {
		Solicitante admin = new Solicitante(UUID.randomUUID(), Perfil.ADMIN);

		assertThatThrownBy(() -> servico.alterar(comando(inspetor.getId(), Perfil.INSPETOR, false, admin)))
				.isInstanceOf(GestaoDePerfilNaoPermitidaException.class);
	}

	@Test
	void usuarioDeOutroPerfilOuInexistenteNaoEEncontrado() {
		Usuario outroGestor = Usuario.novo("Gil", "gil@ifba.edu.br", "hash", Perfil.GESTOR, OffsetDateTime.now());
		when(repositorio.buscarPorId(outroGestor.getId())).thenReturn(Optional.of(outroGestor));

		assertThatThrownBy(() -> servico.alterar(comando(outroGestor.getId(), Perfil.INSPETOR, false, gestor)))
				.isInstanceOf(UsuarioNaoEncontradoException.class);
		assertThatThrownBy(() -> servico.alterar(comando(UUID.randomUUID(), Perfil.INSPETOR, false, gestor)))
				.isInstanceOf(UsuarioNaoEncontradoException.class);
	}

	@Test
	void ativoAusenteEInvalido() {
		assertThatThrownBy(() -> servico.alterar(comando(inspetor.getId(), Perfil.INSPETOR, null, gestor)))
				.isInstanceOf(DadosUsuarioInvalidosException.class);
	}

	private static AlterarSituacaoComando comando(UUID id, Perfil perfil, Boolean ativo, Solicitante solicitante) {
		return new AlterarSituacaoComando(id, perfil, ativo, solicitante);
	}
}
