package com.demo.sipe.extintores.adapter.in.web;

import static com.demo.sipe.SegurancaTeste.comoPerfil;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.awt.Color;
import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.demo.sipe.Imagens;
import com.demo.sipe.TesteIntegracao;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.jayway.jsonpath.JsonPath;

@TesteIntegracao
class PosicaoExtintorTests {

	private static final String URL = "/api/v1/extintores";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void gravaESubstituiAPosicao() throws Exception {
		enviarPlanta();
		String id = criar();

		posicionar(Perfil.GESTOR, id, "{\"posicao_x\": 0.25, \"posicao_y\": 0.75}")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.posicao_x").value(0.25))
				.andExpect(jsonPath("$.posicao_y").value(0.75));
		posicionar(Perfil.GESTOR, id, "{\"posicao_x\": 1, \"posicao_y\": 0}")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.posicao_x").value(1.0))
				.andExpect(jsonPath("$.posicao_y").value(0.0));
	}

	@ParameterizedTest
	@ValueSource(strings = { "{\"posicao_x\": 1.5, \"posicao_y\": 0.5}", "{\"posicao_x\": 0.5, \"posicao_y\": -0.1}",
			"{\"posicao_x\": \"meio\", \"posicao_y\": 0.5}", "{\"posicao_x\": 0.5}" })
	void foraDoIntervaloOuInvalidoRetorna422(String corpo) throws Exception {
		enviarPlanta();

		posicionar(Perfil.GESTOR, criar(), corpo)
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.codigo").value("POSICAO_INVALIDA"));
	}

	@Test
	void semPlantaRetorna422PlantaInexistente() throws Exception {
		String id = criar();
		jdbcTemplate.update("delete from planta_baixa");

		posicionar(Perfil.GESTOR, id, "{\"posicao_x\": 0.5, \"posicao_y\": 0.5}")
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.codigo").value("PLANTA_INEXISTENTE"));
	}

	@Test
	void inexistenteEPermissoes() throws Exception {
		enviarPlanta();
		posicionar(Perfil.GESTOR, UUID.randomUUID().toString(), "{\"posicao_x\": 0.5, \"posicao_y\": 0.5}")
				.andExpect(status().isNotFound());
		posicionar(Perfil.ADMIN, criar(), "{\"posicao_x\": 0.5, \"posicao_y\": 0.5}").andExpect(status().isForbidden());
		posicionar(Perfil.INSPETOR, criar(), "{\"posicao_x\": 0.5, \"posicao_y\": 0.5}").andExpect(status().isForbidden());
	}

	private ResultActions posicionar(Perfil perfil, String id, String corpo) throws Exception {
		return mockMvc.perform(put(URL + "/" + id + "/posicao").with(comoPerfil(perfil))
				.contentType(MediaType.APPLICATION_JSON).content(corpo));
	}

	private void enviarPlanta() throws Exception {
		mockMvc.perform(multipart(HttpMethod.PUT, "/api/v1/planta-baixa")
						.file(new MockMultipartFile("arquivo", "planta.png", "image/png", Imagens.png(Color.WHITE)))
						.with(comoPerfil(Perfil.ADMIN)))
				.andExpect(status().isNoContent());
	}

	private String criar() throws Exception {
		String corpo = """
				{"cod_extintor": "PS-%s", "tipo_agente": "agua", "capacidade": "10 L", "data_fabricacao": "2025-01-01",
				 "data_ultima_inspecao": "%s", "localizacao": "Bloco P"}
				""".formatted(UUID.randomUUID().toString().substring(0, 8), LocalDate.now());
		return JsonPath.read(mockMvc.perform(post(URL).with(comoPerfil(Perfil.GESTOR))
						.contentType(MediaType.APPLICATION_JSON).content(corpo))
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id_extintor");
	}
}
