package com.demo.sipe.extintores.domain.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.demo.sipe.configuracao.domain.model.TipoAgente;

class ExtintorSituacaoDiariaTests {

	private static final LocalDate HOJE = LocalDate.of(2026, 10, 3);
	private static final Vencimentos EM_DIA = new Vencimentos(HOJE, HOJE.plusYears(3), HOJE.plusDays(20));
	private static final Vencimentos VENCIDO = new Vencimentos(HOJE.minusDays(1), HOJE.plusYears(3), HOJE.plusDays(20));

	private static Extintor extintor(SituacaoExtintor situacao) {
		return Extintor.reconstituir(UUID.randomUUID(), "EXT-1", TipoAgente.AGUA, "10 L", LocalDate.of(2024, 1, 1), null,
				null, LocalDate.of(2026, 9, 1), "Bloco A", null, null, situacao, true, OffsetDateTime.now());
	}

	@Test
	void passaAVencidoEVoltaAEmDia() {
		assertThat(extintor(SituacaoExtintor.EM_DIA).comSituacaoEm(VENCIDO, HOJE).getSituacao())
				.isEqualTo(SituacaoExtintor.VENCIDO);
		assertThat(extintor(SituacaoExtintor.VENCIDO).comSituacaoEm(EM_DIA, HOJE).getSituacao())
				.as("o próprio dia do vencimento ainda vale").isEqualTo(SituacaoExtintor.EM_DIA);
	}

	@Test
	void naoSobrescrevePendenteDeRecargaNemCriaCopiaSemMudanca() {
		Extintor pendente = extintor(SituacaoExtintor.PENDENTE_RECARGA);
		Extintor emDia = extintor(SituacaoExtintor.EM_DIA);

		assertThat(pendente.comSituacaoEm(VENCIDO, HOJE)).isSameAs(pendente);
		assertThat(emDia.comSituacaoEm(EM_DIA, HOJE)).isSameAs(emDia);
	}
}
