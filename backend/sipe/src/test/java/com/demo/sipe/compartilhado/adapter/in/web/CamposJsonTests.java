package com.demo.sipe.compartilhado.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class CamposJsonTests {

	private static final JsonMapper JSON = JsonMapper.builder().build();

	private static JsonNode json(String texto) {
		return JSON.readTree(texto);
	}

	private static IllegalArgumentException erro(String campo) {
		return new IllegalArgumentException(campo);
	}

	@Test
	void inteiroPresenteAusente() {
		assertThat(CamposJson.inteiroOpcional(json("{\"dias\": 30}"), "dias", CamposJsonTests::erro)).contains(30);
		assertThat(CamposJson.inteiroOpcional(json("{}"), "dias", CamposJsonTests::erro)).isEmpty();
		assertThat(CamposJson.inteiroOpcional(json("[1]"), "dias", CamposJsonTests::erro)).isEmpty();
	}

	@ParameterizedTest
	@ValueSource(strings = { "\"30\"", "\"trinta\"", "1.5", "null", "true", "99999999999" })
	void valorQueNaoEInteiroIndicaOCampo(String valor) {
		assertThatThrownBy(() -> CamposJson.inteiroOpcional(json("{\"dias\": " + valor + "}"), "dias",
				CamposJsonTests::erro)).hasMessage("dias");
	}

	@Test
	void obrigatorioAusenteEErro() {
		assertThatThrownBy(() -> CamposJson.inteiroObrigatorio(json("{}"), "dias", CamposJsonTests::erro))
				.hasMessage("dias");
	}
}
