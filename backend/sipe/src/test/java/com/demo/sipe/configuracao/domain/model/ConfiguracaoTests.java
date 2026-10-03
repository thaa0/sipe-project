package com.demo.sipe.configuracao.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.OffsetDateTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.demo.sipe.configuracao.domain.exception.ConfiguracaoInvalidaException;

class ConfiguracaoTests {

	private static final OffsetDateTime ONTEM = OffsetDateTime.parse("2026-10-01T10:00:00-03:00");
	private static final OffsetDateTime HOJE = OffsetDateTime.parse("2026-10-02T10:00:00-03:00");

	private final Configuracao configuracao = Configuracao.inicial(90, 15, ONTEM);

	@Test
	void alterarSoAFrequenciaMantemAAntecedencia() {
		configuracao.alterar(30, null, HOJE);

		assertThat(configuracao.getFrequenciaInspecaoDias()).isEqualTo(30);
		assertThat(configuracao.getDiasAntecedenciaAlerta()).isEqualTo(15);
		assertThat(configuracao.getAtualizadoEm()).isEqualTo(HOJE);
	}

	@Test
	void alterarSoAAntecedenciaMantemAFrequencia() {
		configuracao.alterar(null, 20, HOJE);

		assertThat(configuracao.getFrequenciaInspecaoDias()).isEqualTo(90);
		assertThat(configuracao.getDiasAntecedenciaAlerta()).isEqualTo(20);
	}

	@Test
	void alterarOsDois() {
		configuracao.alterar(60, 10, HOJE);

		assertThat(configuracao.getFrequenciaInspecaoDias()).isEqualTo(60);
		assertThat(configuracao.getDiasAntecedenciaAlerta()).isEqualTo(10);
	}

	@ParameterizedTest
	@ValueSource(ints = { 0, -1 })
	void valorMenorQueUmEmQualquerCampoNaoAlteraNada(int invalido) {
		assertThatThrownBy(() -> configuracao.alterar(30, invalido, HOJE))
				.isInstanceOf(ConfiguracaoInvalidaException.class)
				.extracting("codigo").isEqualTo("CONFIG_INVALIDA");
		assertThatThrownBy(() -> configuracao.alterar(invalido, 10, HOJE))
				.isInstanceOf(ConfiguracaoInvalidaException.class);

		assertThat(configuracao.getFrequenciaInspecaoDias()).isEqualTo(90);
		assertThat(configuracao.getDiasAntecedenciaAlerta()).isEqualTo(15);
		assertThat(configuracao.getAtualizadoEm()).isEqualTo(ONTEM);
	}

	@Test
	void semNenhumCampoEInvalido() {
		assertThatThrownBy(() -> configuracao.alterar(null, null, HOJE))
				.isInstanceOf(ConfiguracaoInvalidaException.class);
	}

	@Test
	void antecedenciaMenorQueUmEhRecusadaNaCriacao() {
		assertThatThrownBy(() -> Configuracao.inicial(30, 0, HOJE)).isInstanceOf(ConfiguracaoInvalidaException.class);
	}
}
