package com.demo.sipe.configuracao.adapter.in.web;

import static com.demo.sipe.SegurancaTeste.comoPerfil;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.OffsetDateTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.demo.sipe.TesteIntegracao;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.jayway.jsonpath.JsonPath;

@TesteIntegracao
class ConfiguracaoControllerTests {

	private static final String URL = "/api/v1/configuracao";

	@Autowired
	private MockMvc mockMvc;

	@Test
	void adminConsultaConfiguracaoEmSnakeCase() throws Exception {
		mockMvc.perform(get(URL).with(comoPerfil(Perfil.ADMIN)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.frequencia_inspecao_dias").isNumber())
				.andExpect(jsonPath("$.dias_antecedencia_alerta").value(15))
				.andExpect(jsonPath("$.atualizado_em").isString());
	}

	@Test
	void adminAlteraIntervaloParaTrintaEAtualizadoEmMuda() throws Exception {
		OffsetDateTime antes = atualizadoEm(mockMvc.perform(get(URL).with(comoPerfil(Perfil.ADMIN))).andReturn().getResponse().getContentAsString());

		mockMvc.perform(patch(URL).with(comoPerfil(Perfil.ADMIN)).contentType(MediaType.APPLICATION_JSON)
						.content("{\"frequencia_inspecao_dias\": 30}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.frequencia_inspecao_dias").value(30));

		String corpo = mockMvc.perform(get(URL).with(comoPerfil(Perfil.ADMIN)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.frequencia_inspecao_dias").value(30))
				.andReturn().getResponse().getContentAsString();
		assertThat(atualizadoEm(corpo)).isAfter(antes);
	}

	@ParameterizedTest
	@ValueSource(strings = { "{\"frequencia_inspecao_dias\": 0}", "{\"frequencia_inspecao_dias\": -5}", "{}" })
	void valorMenorQueUmOuAusenteRetorna422(String corpo) throws Exception {
		mockMvc.perform(patch(URL).with(comoPerfil(Perfil.ADMIN)).contentType(MediaType.APPLICATION_JSON).content(corpo))
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.codigo").value("CONFIG_INVALIDA"))
				.andExpect(jsonPath("$.detalhes[0].campo").value("frequencia_inspecao_dias"));
	}

	@Test
	void valorTextoRetorna400() throws Exception {
		mockMvc.perform(patch(URL).with(comoPerfil(Perfil.ADMIN)).contentType(MediaType.APPLICATION_JSON)
						.content("{\"frequencia_inspecao_dias\": \"trinta\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.codigo").value("REQUISICAO_INVALIDA"));
	}

	@ParameterizedTest
	@ValueSource(strings = { "GESTOR", "INSPETOR" })
	void gestorEInspetorRecebem403(Perfil perfil) throws Exception {
		mockMvc.perform(patch(URL).with(comoPerfil(perfil))
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"frequencia_inspecao_dias\": 30}"))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.codigo").value("ACESSO_NEGADO"));
	}

	@Test
	void semAutenticacaoRetorna401() throws Exception {
		mockMvc.perform(patch(URL).contentType(MediaType.APPLICATION_JSON)
						.content("{\"frequencia_inspecao_dias\": 30}"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.codigo").value("NAO_AUTENTICADO"));
	}

	private static OffsetDateTime atualizadoEm(String json) {
		return OffsetDateTime.parse(JsonPath.read(json, "$.atualizado_em"));
	}
}
