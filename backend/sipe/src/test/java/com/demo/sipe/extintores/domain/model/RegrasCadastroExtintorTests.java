package com.demo.sipe.extintores.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.OffsetDateTime;

import org.junit.jupiter.api.Test;

import com.demo.sipe.configuracao.domain.model.TipoAgente;
import com.demo.sipe.extintores.domain.exception.DadosExtintorInvalidosException;

class RegrasCadastroExtintorTests {

	private static DadosBrutosExtintor brutos(String cod, String tipo, String fabricacao, String recarga,
			String inspecao) {
		return new DadosBrutosExtintor(cod, tipo, "6 kg", fabricacao, recarga, null, inspecao, "Bloco A");
	}

	@Test
	void converteCamposValidosComTrim() {
		DadosExtintor dados = RegrasCadastroExtintor.converter(
				brutos("  EXT-001 ", "co2", "2024-01-15", "", "2026-09-01"), RegrasCadastroExtintor.ISO);

		assertThat(dados.codExtintor()).isEqualTo("EXT-001");
		assertThat(dados.tipoAgente()).isEqualTo(TipoAgente.CO2);
		assertThat(dados.dataFabricacao()).isEqualTo(LocalDate.of(2024, 1, 15));
		assertThat(dados.dataUltimaRecarga()).isNull();
	}

	@Test
	void formatoBrasileiroParaAPlanilha() {
		DadosExtintor dados = RegrasCadastroExtintor.converter(
				brutos("EXT-002", "agua", "15-01-2024", "10-03-2026", "01-09-2026"), RegrasCadastroExtintor.BRASILEIRO);

		assertThat(dados.dataUltimaRecarga()).isEqualTo(LocalDate.of(2026, 3, 10));
	}

	@Test
	void devolveTodosOsProblemasApontandoOsCampos() {
		assertThatThrownBy(() -> RegrasCadastroExtintor.converter(
				new DadosBrutosExtintor(" ", "espuma", null, "2024-02-30", "15/01/2024", null, null, ""),
				RegrasCadastroExtintor.ISO))
				.isInstanceOf(DadosExtintorInvalidosException.class)
				.extracting("detalhes").asList().extracting("campo")
				.containsExactly("cod_extintor", "tipo_agente", "capacidade", "data_fabricacao", "data_ultima_recarga",
						"data_ultima_inspecao", "localizacao");
	}

	@Test
	void dataQueNaoExisteEInvalida() {
		assertThatThrownBy(() -> RegrasCadastroExtintor.converter(
				brutos("EXT-3", "agua", "2024-02-30", null, "2026-09-01"), RegrasCadastroExtintor.ISO))
				.isInstanceOf(DadosExtintorInvalidosException.class)
				.hasFieldOrPropertyWithValue("codigo", "DADOS_INVALIDOS");
	}

	@Test
	void situacaoInicial() {
		DadosExtintor dados = RegrasCadastroExtintor.converter(
				brutos("EXT-4", "agua", "2024-01-15", null, "2026-09-01"), RegrasCadastroExtintor.ISO);
		Vencimentos emDia = new Vencimentos(LocalDate.of(2027, 1, 1), LocalDate.of(2029, 1, 1), LocalDate.of(2026, 10, 1));
		Vencimentos recargaVencida = new Vencimentos(LocalDate.of(2025, 1, 15), LocalDate.of(2029, 1, 1),
				LocalDate.of(2026, 10, 1));
		LocalDate hoje = LocalDate.of(2026, 9, 15);

		Extintor novo = Extintor.novo(dados, emDia, hoje, OffsetDateTime.now());
		assertThat(novo.getSituacao()).isEqualTo(SituacaoExtintor.EM_DIA);
		assertThat(novo.isAtivo()).isTrue();
		assertThat(novo.getId()).isNotNull();
		assertThat(Extintor.novo(dados, recargaVencida, hoje, OffsetDateTime.now()).getSituacao())
				.isEqualTo(SituacaoExtintor.VENCIDO);
	}
}
