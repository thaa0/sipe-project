package com.demo.sipe.extintores.domain.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.demo.sipe.configuracao.domain.model.TipoAgente;

class ExtintorEdicaoTests {

	private static final LocalDate HOJE = LocalDate.of(2026, 10, 3);
	private static final Vencimentos EM_DIA = new Vencimentos(HOJE.plusMonths(6), HOJE.plusYears(3), HOJE.plusDays(20));
	private static final Vencimentos VENCIDO = new Vencimentos(HOJE.minusDays(1), HOJE.plusYears(3), HOJE.plusDays(20));

	private static Extintor extintor(SituacaoExtintor situacao) {
		return Extintor.reconstituir(UUID.randomUUID(), "EXT-1", TipoAgente.AGUA, "10 L", LocalDate.of(2024, 1, 1), null,
				null, LocalDate.of(2026, 9, 1), "Bloco A", null, null, situacao, true, OffsetDateTime.now());
	}

	private static DadosExtintor dados() {
		return new DadosExtintor("EXT-1B", TipoAgente.CO2, "6 kg", LocalDate.of(2024, 1, 1), LocalDate.of(2026, 8, 1),
				null, LocalDate.of(2026, 9, 1), "Bloco C");
	}

	@Test
	void mantemIdEAtualizaDadosESituacao() {
		Extintor original = extintor(SituacaoExtintor.VENCIDO);

		Extintor editado = original.editado(dados(), EM_DIA, HOJE);

		assertThat(editado.getId()).isEqualTo(original.getId());
		assertThat(editado.getCodExtintor()).isEqualTo("EXT-1B");
		assertThat(editado.getLocalizacao()).isEqualTo("Bloco C");
		assertThat(editado.getSituacao()).isEqualTo(SituacaoExtintor.EM_DIA);
		assertThat(editado.getCriadoEm()).isEqualTo(original.getCriadoEm());
	}

	@Test
	void pendenteDeRecargaNaoESobrescrito() {
		assertThat(extintor(SituacaoExtintor.PENDENTE_RECARGA).editado(dados(), EM_DIA, HOJE).getSituacao())
				.isEqualTo(SituacaoExtintor.PENDENTE_RECARGA);
		assertThat(extintor(SituacaoExtintor.EM_DIA).editado(dados(), VENCIDO, HOJE).getSituacao())
				.isEqualTo(SituacaoExtintor.VENCIDO);
	}
}
