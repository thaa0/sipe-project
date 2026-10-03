package com.demo.sipe.configuracao.adapter.in.web;

import static com.demo.sipe.SegurancaTeste.comoPerfil;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.OffsetDateTime;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.demo.sipe.TesteIntegracao;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.jayway.jsonpath.JsonPath;

@TesteIntegracao
class ConfiguracaoControllerTests {

	private static final String URL = "/api/v1/configuracao";

	@Autowired
	private MockMvc mockMvc;

	/** O contexto é compartilhado entre classes de teste: volta aos valores da carga inicial (@TesteIntegracao). */
	@AfterEach
	void restaurarValoresDaCargaInicial() throws Exception {
		atualizar(Perfil.ADMIN, "{\"frequencia_inspecao_dias\": 90, \"dias_antecedencia_alerta\": 15}")
				.andExpect(status().isOk());
	}

	@Test
	void adminConsultaConfiguracaoEmSnakeCase() throws Exception {
		mockMvc.perform(get(URL).with(comoPerfil(Perfil.ADMIN)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.frequencia_inspecao_dias").isNumber())
				.andExpect(jsonPath("$.dias_antecedencia_alerta").isNumber())
				.andExpect(jsonPath("$.atualizado_em").isString());
	}

	@Test
	void adminAlteraIntervaloParaTrintaEAtualizadoEmMuda() throws Exception {
		OffsetDateTime antes = atualizadoEm(consultar());

		atualizar(Perfil.ADMIN, "{\"frequencia_inspecao_dias\": 30}")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.frequencia_inspecao_dias").value(30));

		String corpo = consultar();
		assertThat((Integer) JsonPath.read(corpo, "$.frequencia_inspecao_dias")).isEqualTo(30);
		assertThat(atualizadoEm(corpo)).isAfter(antes);
	}

	@Test
	void adminDefineSoAAntecedenciaSemMexerNoIntervalo() throws Exception {
		Integer intervalo = JsonPath.read(consultar(), "$.frequencia_inspecao_dias");

		atualizar(Perfil.ADMIN, "{\"dias_antecedencia_alerta\": 15}")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.dias_antecedencia_alerta").value(15))
				.andExpect(jsonPath("$.frequencia_inspecao_dias").value(intervalo));

		mockMvc.perform(get(URL).with(comoPerfil(Perfil.ADMIN)))
				.andExpect(jsonPath("$.dias_antecedencia_alerta").value(15));
	}

	@Test
	void adminAlteraOsDoisCamposJuntos() throws Exception {
		atualizar(Perfil.ADMIN, "{\"frequencia_inspecao_dias\": 45, \"dias_antecedencia_alerta\": 10}")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.frequencia_inspecao_dias").value(45))
				.andExpect(jsonPath("$.dias_antecedencia_alerta").value(10));
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"{\"frequencia_inspecao_dias\": 0}",
			"{\"frequencia_inspecao_dias\": -5}",
			"{\"frequencia_inspecao_dias\": \"trinta\"}",
			"{\"dias_antecedencia_alerta\": 0}",
			"{\"dias_antecedencia_alerta\": -1}",
			"{\"dias_antecedencia_alerta\": \"quinze\"}",
			"{\"dias_antecedencia_alerta\": 2.5}",
			"{\"dias_antecedencia_alerta\": null}",
			"{\"frequencia_inspecao_dias\": 30, \"dias_antecedencia_alerta\": 0}",
			"{}" })
	void valorInvalidoOuAusenteRetorna422(String corpo) throws Exception {
		atualizar(Perfil.ADMIN, corpo)
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.codigo").value("CONFIG_INVALIDA"))
				.andExpect(jsonPath("$.detalhes[0].campo").isString());
	}

	@Test
	void valorInvalidoNaoAlteraOOutroCampo() throws Exception {
		Integer intervalo = JsonPath.read(consultar(), "$.frequencia_inspecao_dias");

		atualizar(Perfil.ADMIN, "{\"frequencia_inspecao_dias\": 77, \"dias_antecedencia_alerta\": 0}")
				.andExpect(status().isUnprocessableContent());

		assertThat((Integer) JsonPath.read(consultar(), "$.frequencia_inspecao_dias")).isEqualTo(intervalo);
	}

	@ParameterizedTest
	@ValueSource(strings = { "GESTOR", "INSPETOR" })
	void gestorEInspetorRecebem403(Perfil perfil) throws Exception {
		atualizar(perfil, "{\"dias_antecedencia_alerta\": 15}")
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

	private String consultar() throws Exception {
		return mockMvc.perform(get(URL).with(comoPerfil(Perfil.ADMIN))).andReturn().getResponse().getContentAsString();
	}

	private ResultActions atualizar(Perfil perfil, String corpo) throws Exception {
		return mockMvc.perform(patch(URL).with(comoPerfil(perfil)).contentType(MediaType.APPLICATION_JSON).content(corpo));
	}

	private static OffsetDateTime atualizadoEm(String json) {
		return OffsetDateTime.parse(JsonPath.read(json, "$.atualizado_em"));
	}
}
