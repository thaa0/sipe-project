package com.demo.sipe.notificacao.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.demo.sipe.notificacao.application.port.out.EnvioEmailPort;
import com.demo.sipe.notificacao.application.port.out.ExtintoresNotificacaoPort;
import com.demo.sipe.notificacao.application.port.out.UsuariosNotificacaoPort;
import com.demo.sipe.notificacao.domain.exception.EnvioEmailException;
import com.demo.sipe.notificacao.domain.model.Email;
import com.demo.sipe.ocorrencias.domain.model.OcorrenciaRegistrada;
import com.demo.sipe.ocorrencias.domain.model.TipoOcorrencia;

class NotificarOcorrenciaServiceTests {

	private static final OcorrenciaRegistrada OCORRENCIA = new OcorrenciaRegistrada(UUID.randomUUID(),
			UUID.randomUUID(), UUID.randomUUID(), TipoOcorrencia.EXTRAVIO_FURTO, "Sumiu",
			OffsetDateTime.parse("2026-10-03T17:30:00Z"), null);

	private final List<Email> enviados = new ArrayList<>();

	private NotificarOcorrenciaService servico(List<String> gestores, EnvioEmailPort envio) {
		UsuariosNotificacaoPort usuarios = new UsuariosNotificacaoPort() {
			@Override
			public List<String> emailsGestoresAtivos() {
				return gestores;
			}

			@Override
			public Optional<Contato> contato(UUID idUsuario) {
				return Optional.of(new Contato("Gil Gestor", "gil@ifba.edu.br"));
			}
		};
		ExtintoresNotificacaoPort extintores = id -> Optional
				.of(new ExtintoresNotificacaoPort.ExtintorResumo("EXT-9", "Bloco B"));
		return new NotificarOcorrenciaService(usuarios, extintores, envio, ZoneId.of("America/Bahia"));
	}

	@Test
	void enviaUmEmailATodosOsGestoresComHoraDoCampus() {
		servico(List.of("a@ifba.edu.br", "b@ifba.edu.br"), enviados::add).notificar(OCORRENCIA);

		assertThat(enviados).singleElement().satisfies(email -> {
			assertThat(email.destinatarios()).containsExactly("a@ifba.edu.br", "b@ifba.edu.br");
			assertThat(email.assunto()).isEqualTo("[SIPE] Ocorrência: Extravio ou furto (EXT-9)");
			assertThat(email.corpo()).contains("Data e hora: 03/10/2026 às 14:30",
					"Situação do extintor: foi desativado.", "Aberta por: Gil Gestor (gil@ifba.edu.br)");
		});
	}

	@Test
	void semGestorAtivoNaoEnvia() {
		servico(List.of(), enviados::add).notificar(OCORRENCIA);

		assertThat(enviados).isEmpty();
	}

	@Test
	void falhaDoSmtpNaoPropaga() {
		EnvioEmailPort quebrado = email -> {
			throw new EnvioEmailException("SMTP fora do ar", null);
		};

		assertThatCode(() -> servico(List.of("a@ifba.edu.br"), quebrado).notificar(OCORRENCIA))
				.doesNotThrowAnyException();
	}
}
