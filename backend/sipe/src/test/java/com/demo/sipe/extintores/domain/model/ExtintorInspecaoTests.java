package com.demo.sipe.extintores.domain.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.demo.sipe.configuracao.domain.model.TipoAgente;

class ExtintorInspecaoTests {

	private static final LocalDate HOJE = LocalDate.of(2026, 10, 3);
	private static final ParametrosVencimento PARAMETROS = new ParametrosVencimento(
			Map.of(TipoAgente.AGUA, new ParametrosVencimento.Prazos(12, 60)), 90);

	/** Fabricado há 2 anos sem recarga: recarga vencida. */
	private static Extintor extintor(SituacaoExtintor situacao, LocalDate ultimaInspecao) {
		return Extintor.reconstituir(UUID.randomUUID(), "EXT-1", TipoAgente.AGUA, "10 L", HOJE.minusYears(2), null,
				null, ultimaInspecao, "Bloco A", null, null, situacao, true, OffsetDateTime.now());
	}

	@Test
	void atualizaUltimaInspecaoSoSeMaisRecente() {
		Extintor extintor = extintor(SituacaoExtintor.VENCIDO, HOJE.minusDays(5));

		assertThat(extintor.inspecionado(new EfeitosInspecao(HOJE, null, null), PARAMETROS, HOJE)
				.getDataUltimaInspecao()).isEqualTo(HOJE);
		assertThat(extintor.inspecionado(new EfeitosInspecao(HOJE.minusDays(10), null, null), PARAMETROS, HOJE)
				.getDataUltimaInspecao()).isEqualTo(HOJE.minusDays(5));
	}

	@Test
	void recargaETesteInformadosAtualizamDatasESituacao() {
		Extintor inspecionado = extintor(SituacaoExtintor.VENCIDO, HOJE.minusDays(5))
				.inspecionado(new EfeitosInspecao(HOJE, HOJE.minusDays(1), HOJE.minusDays(2)), PARAMETROS, HOJE);

		assertThat(inspecionado.getDataUltimaRecarga()).isEqualTo(HOJE.minusDays(1));
		assertThat(inspecionado.getDataUltimoTesteHidrostatico()).isEqualTo(HOJE.minusDays(2));
		assertThat(inspecionado.getSituacao()).isEqualTo(SituacaoExtintor.EM_DIA);
	}

	@Test
	void semRecargaContinuaVencido() {
		assertThat(extintor(SituacaoExtintor.VENCIDO, HOJE.minusDays(5))
				.inspecionado(new EfeitosInspecao(HOJE, null, null), PARAMETROS, HOJE).getSituacao())
				.isEqualTo(SituacaoExtintor.VENCIDO);
	}

	@Test
	void pendenteDeRecargaSoSaiComRecargaInformada() {
		Extintor pendente = extintor(SituacaoExtintor.PENDENTE_RECARGA, HOJE.minusDays(5));

		assertThat(pendente.inspecionado(new EfeitosInspecao(HOJE, null, HOJE), PARAMETROS, HOJE).getSituacao())
				.isEqualTo(SituacaoExtintor.PENDENTE_RECARGA);
		assertThat(pendente.inspecionado(new EfeitosInspecao(HOJE, HOJE, null), PARAMETROS, HOJE).getSituacao())
				.isEqualTo(SituacaoExtintor.EM_DIA);
	}

	@Test
	void usoEmergencialDeixaPendenteDeRecarga() {
		Extintor pendente = extintor(SituacaoExtintor.EM_DIA, HOJE).pendenteDeRecarga();

		assertThat(pendente.getSituacao()).isEqualTo(SituacaoExtintor.PENDENTE_RECARGA);
		assertThat(pendente.isAtivo()).isTrue();
	}
}
