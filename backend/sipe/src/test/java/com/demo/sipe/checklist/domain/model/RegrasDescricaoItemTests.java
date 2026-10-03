package com.demo.sipe.checklist.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.demo.sipe.checklist.domain.exception.DescricaoItemInvalidaException;

class RegrasDescricaoItemTests {

	private final RegrasDescricaoItem regras = new RegrasDescricaoItem(10);

	@Test
	void removeEspacosDasPontas() {
		assertThat(regras.validar("  Lacre  ")).isEqualTo("Lacre");
	}

	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = { "   ", "12345678901" })
	void vaziaOuLongaDemaisEInvalida(String descricao) {
		assertThatThrownBy(() -> regras.validar(descricao)).isInstanceOf(DescricaoItemInvalidaException.class);
	}
}
