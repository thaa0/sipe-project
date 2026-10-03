package com.demo.sipe.notificacao.domain.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class ModeloEmailInspecaoNaoRegistradaTests {

	private static InspecaoNaoRegistrada inspecao(byte[] foto, LocalDate recarga) {
		return new InspecaoNaoRegistrada("inexistente", "EXT-404", "digitado", UUID.randomUUID(),
				OffsetDateTime.parse("2026-10-03T09:15:00-03:00"), OffsetDateTime.parse("2026-10-03T15:40:00Z"),
				"Não conforme", null,
				List.of(new InspecaoNaoRegistrada.Item("Lacre intacto", "Não conforme", "Rompido"),
						new InspecaoNaoRegistrada.Item("Manômetro", "Conforme", null)),
				recarga, null, foto);
	}

	@Test
	void assuntoExatoECorpoComOsCamposDaFonte() {
		Email email = ModeloEmailInspecaoNaoRegistrada.montar(inspecao(null, LocalDate.of(2026, 10, 1)),
				"Inês Inspetora", "ines@ifba.edu.br", ZoneId.of("America/Bahia"), List.of("g@ifba.edu.br"));

		assertThat(email.assunto())
				.isEqualTo("[SIPE] Inspeção não registrada: extintor não encontrado ou desativado (EXT-404)");
		assertThat(email.corpo()).contains("Motivo: extintor inexistente", "Código informado: EXT-404 (digitado)",
				"Inspetor: Inês Inspetora (ines@ifba.edu.br)",
				"Data/hora da inspeção (aparelho): 03/10/2026 às 09:15 (UTC-03:00)",
				"Recebida pelo sistema em: 03/10/2026 às 12:40", "Status geral: Não conforme",
				"Observação geral: —", "Recarga realizada em: 01/10/2026",
				"- Lacre intacto: Não conforme — Rompido\n- Manômetro: Conforme\n");
		assertThat(email.corpo()).doesNotContain("Teste hidrostático", "foto");
		assertThat(email.anexos()).isEmpty();
	}

	@Test
	void fotoVaiAnexa() {
		byte[] foto = { (byte) 0xFF, (byte) 0xD8, (byte) 0xFF };

		Email email = ModeloEmailInspecaoNaoRegistrada.montar(inspecao(foto, null), "I", "i@ifba.edu.br",
				ZoneId.of("America/Bahia"), List.of("g@ifba.edu.br"));

		assertThat(email.corpo()).contains("A foto enviada está anexa.");
		assertThat(email.anexos()).singleElement().extracting(Email.Anexo::nome).isEqualTo("foto-inspecao.jpg");
	}
}
