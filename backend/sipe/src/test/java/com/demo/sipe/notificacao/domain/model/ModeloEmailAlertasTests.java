package com.demo.sipe.notificacao.domain.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

class ModeloEmailAlertasTests {

	private static final LocalDate HOJE = LocalDate.of(2026, 10, 3);

	@Test
	void duasSecoesOrdenadasPorData() {
		Email email = ModeloEmailAlertas.montar(
				List.of(new ItemAlertaVencimento("EXT-2", "Bloco B", "Recarga", LocalDate.of(2026, 10, 13)),
						new ItemAlertaVencimento("EXT-1", "Bloco A", "Inspeção", LocalDate.of(2026, 10, 5))),
				List.of(new ItemAlertaVencimento("EXT-3", "Bloco C", "Teste hidrostático", LocalDate.of(2026, 10, 1))),
				HOJE, List.of("g@ifba.edu.br"));

		assertThat(email.assunto()).isEqualTo("[SIPE] Alerta de vencimento: 2 a vencer, 1 vencido");
		assertThat(email.corpo()).contains("Resumo de vencimentos dos extintores em 03/10/2026.",
				"A VENCER (2)\n- EXT-1 · Bloco A — Inspeção vence em 05/10/2026\n"
						+ "- EXT-2 · Bloco B — Recarga vence em 13/10/2026\n",
				"VENCIDOS (1)\n- EXT-3 · Bloco C — Teste hidrostático venceu em 01/10/2026\n");
		assertThat(email.anexos()).isEmpty();
	}

	@Test
	void secaoVaziaNaoAparece() {
		Email email = ModeloEmailAlertas.montar(List.of(),
				List.of(new ItemAlertaVencimento("EXT-3", "Bloco C", "Recarga", LocalDate.of(2026, 10, 1)),
						new ItemAlertaVencimento("EXT-4", "Bloco D", "Recarga", LocalDate.of(2026, 9, 1))),
				HOJE, List.of("g@ifba.edu.br"));

		assertThat(email.assunto()).isEqualTo("[SIPE] Alerta de vencimento: 0 a vencer, 2 vencidos");
		assertThat(email.corpo()).doesNotContain("A VENCER").contains("VENCIDOS (2)");
	}
}
