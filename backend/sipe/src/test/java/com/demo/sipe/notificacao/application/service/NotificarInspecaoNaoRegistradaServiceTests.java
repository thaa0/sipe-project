package com.demo.sipe.notificacao.application.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.demo.sipe.notificacao.application.port.out.UsuariosNotificacaoPort;
import com.demo.sipe.notificacao.domain.exception.EnvioEmailException;
import com.demo.sipe.notificacao.domain.model.InspecaoNaoRegistrada;

class NotificarInspecaoNaoRegistradaServiceTests {

	@Test
	void semGestorAtivoFalhaParaOAparelhoManterAPendencia() {
		UsuariosNotificacaoPort semGestores = new UsuariosNotificacaoPort() {
			@Override
			public List<String> emailsGestoresAtivos() {
				return List.of();
			}

			@Override
			public Optional<Contato> contato(UUID idUsuario) {
				return Optional.empty();
			}
		};
		var servico = new NotificarInspecaoNaoRegistradaService(semGestores, email -> {
		}, ZoneId.of("America/Bahia"));

		assertThatThrownBy(() -> servico.notificar(new InspecaoNaoRegistrada("inexistente", "X", "QR",
				UUID.randomUUID(), OffsetDateTime.now(), OffsetDateTime.now(), "Conforme", null, List.of(), null, null,
				null))).isInstanceOf(EnvioEmailException.class);
	}
}
