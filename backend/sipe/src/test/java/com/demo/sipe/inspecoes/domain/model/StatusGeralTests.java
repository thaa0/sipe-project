package com.demo.sipe.inspecoes.domain.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

class StatusGeralTests {

	@Test
	void naoConformeSeAlgumItemForNaoConforme() {
		assertThat(StatusGeral.de(List.of(StatusItem.CONFORME, StatusItem.NAO_CONFORME, StatusItem.NAO_APLICAVEL)))
				.isEqualTo(StatusGeral.NAO_CONFORME);
	}

	@Test
	void conformeQuandoNenhumItemEhNaoConforme() {
		assertThat(StatusGeral.de(List.of(StatusItem.CONFORME, StatusItem.NAO_APLICAVEL)))
				.isEqualTo(StatusGeral.CONFORME);
		assertThat(StatusGeral.de(List.of(StatusItem.NAO_APLICAVEL))).isEqualTo(StatusGeral.CONFORME);
	}
}
