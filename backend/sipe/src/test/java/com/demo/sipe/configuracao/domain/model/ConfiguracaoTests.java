package com.demo.sipe.configuracao.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.OffsetDateTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.demo.sipe.configuracao.domain.exception.ConfiguracaoInvalidaException;

class ConfiguracaoTests {

	private static final OffsetDateTime ONTEM = OffsetDateTime.parse("2026-10-01T10:00:00-03:00");
	private static final OffsetDateTime HOJE = OffsetDateTime.parse("2026-10-02T10:00:00-03:00");

	@Test
	void alterarFrequenciaAtualizaValorEData() {
		Configuracao configuracao = Configuracao.inicial(90, 15, ONTEM);

		configuracao.alterarFrequenciaInspecao(30, HOJE);

		assertThat(configuracao.getFrequenciaInspecaoDias()).isEqualTo(30);
		assertThat(configuracao.getAtualizadoEm()).isEqualTo(HOJE);
		assertThat(configuracao.getDiasAntecedenciaAlerta()).isEqualTo(15);
	}

	@ParameterizedTest
	@NullSource
	@ValueSource(ints = { 0, -1 })
	void frequenciaMenorQueUmEhRecusadaEValorNaoMuda(Integer dias) {
		Configuracao configuracao = Configuracao.inicial(90, 15, ONTEM);

		assertThatThrownBy(() -> configuracao.alterarFrequenciaInspecao(dias, HOJE))
				.isInstanceOf(ConfiguracaoInvalidaException.class)
				.extracting("codigo").isEqualTo("CONFIG_INVALIDA");
		assertThat(configuracao.getFrequenciaInspecaoDias()).isEqualTo(90);
		assertThat(configuracao.getAtualizadoEm()).isEqualTo(ONTEM);
	}

	@Test
	void antecedenciaNegativaEhRecusadaNaCriacao() {
		assertThatThrownBy(() -> Configuracao.inicial(30, -1, HOJE))
				.isInstanceOf(ConfiguracaoInvalidaException.class);
	}
}
