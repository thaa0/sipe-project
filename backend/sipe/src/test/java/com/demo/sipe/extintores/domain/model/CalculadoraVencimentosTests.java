package com.demo.sipe.extintores.domain.model;

import static com.demo.sipe.configuracao.domain.model.TipoAgente.AGUA;
import static com.demo.sipe.configuracao.domain.model.TipoAgente.CO2;
import static com.demo.sipe.configuracao.domain.model.TipoAgente.PO_QUIMICO;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.demo.sipe.configuracao.domain.model.TipoAgente;

class CalculadoraVencimentosTests {

	private static final LocalDate FABRICACAO = LocalDate.of(2024, 1, 15);
	private static final LocalDate INSPECAO = LocalDate.of(2026, 9, 1);

	/** Norma do IFBA: pó químico e água 12/60 meses, CO2 6/60 meses; inspeção a cada 30 dias. */
	private static final ParametrosVencimento NORMA = new ParametrosVencimento(Map.of(
			PO_QUIMICO, new ParametrosVencimento.Prazos(12, 60),
			AGUA, new ParametrosVencimento.Prazos(12, 60),
			CO2, new ParametrosVencimento.Prazos(6, 60)), 30);

	private static ReferenciasVencimento referencias(TipoAgente tipo, LocalDate recarga, LocalDate teste) {
		return new ReferenciasVencimento(tipo, FABRICACAO, recarga, teste, INSPECAO);
	}

	@Test
	void semRecargaNemTesteContaDaFabricacao() {
		Vencimentos v = CalculadoraVencimentos.calcular(referencias(PO_QUIMICO, null, null), NORMA);

		assertThat(v.recarga()).isEqualTo(LocalDate.of(2025, 1, 15));
		assertThat(v.testeHidrostatico()).isEqualTo(LocalDate.of(2029, 1, 15));
		assertThat(v.inspecao()).isEqualTo(LocalDate.of(2026, 10, 1));
	}

	@Test
	void comRecargaETesteContaDasUltimasDatas() {
		Vencimentos v = CalculadoraVencimentos.calcular(
				referencias(AGUA, LocalDate.of(2026, 3, 10), LocalDate.of(2025, 6, 20)), NORMA);

		assertThat(v.recarga()).isEqualTo(LocalDate.of(2027, 3, 10));
		assertThat(v.testeHidrostatico()).isEqualTo(LocalDate.of(2030, 6, 20));
	}

	@Test
	void co2TemRecargaDeSeisMeses() {
		Vencimentos v = CalculadoraVencimentos.calcular(referencias(CO2, LocalDate.of(2026, 5, 31), null), NORMA);

		assertThat(v.recarga()).isEqualTo(LocalDate.of(2026, 11, 30));
		assertThat(v.testeHidrostatico()).isEqualTo(LocalDate.of(2029, 1, 15));
	}

	@Test
	void mudancaDePrazoMudaOVencimento() {
		ParametrosVencimento co2Em4Meses = new ParametrosVencimento(
				Map.of(CO2, new ParametrosVencimento.Prazos(4, 60)), 90);

		Vencimentos v = CalculadoraVencimentos.calcular(referencias(CO2, LocalDate.of(2026, 5, 31), null), co2Em4Meses);

		assertThat(v.recarga()).isEqualTo(LocalDate.of(2026, 9, 30));
		assertThat(v.inspecao()).isEqualTo(LocalDate.of(2026, 11, 30));
	}

	@Test
	void vencidoSoDepoisDoDiaDoVencimento() {
		Vencimentos v = new Vencimentos(LocalDate.of(2026, 10, 3), LocalDate.of(2030, 1, 1), LocalDate.of(2026, 12, 1));

		assertThat(v.algumVencidoEm(LocalDate.of(2026, 10, 3))).isFalse();
		assertThat(v.algumVencidoEm(LocalDate.of(2026, 10, 4))).isTrue();
	}
}
