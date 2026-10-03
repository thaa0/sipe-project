package com.demo.sipe.extintores.adapter.in.web;

import static com.demo.sipe.SegurancaTeste.comoPerfil;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.awt.Color;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import com.demo.sipe.Imagens;
import com.demo.sipe.TesteIntegracao;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.jayway.jsonpath.JsonPath;

@TesteIntegracao
class PlantaExtintoresTests {

	private static final String URL = "/api/v1/planta-baixa/extintores";

	@Autowired
	private MockMvc mockMvc;

	@Test
	void soAtivosComPosicaoEComOsCamposDoMarcador() throws Exception {
		mockMvc.perform(multipart(HttpMethod.PUT, "/api/v1/planta-baixa")
						.file(new MockMultipartFile("arquivo", "p.png", "image/png", Imagens.png(Color.WHITE)))
						.with(comoPerfil(Perfil.ADMIN)))
				.andExpect(status().isNoContent());
		String posicionado = criar();
		String semPosicao = criar();
		String desativado = criar();
		posicionar(posicionado, "0.4", "0.6");
		posicionar(desativado, "0.1", "0.1");
		mockMvc.perform(post("/api/v1/extintores/" + desativado + "/desativar").with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isOk());

		String corpo = mockMvc.perform(get(URL).with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isOk()).andReturn().getResponse().getContentAsString();

		List<String> ids = JsonPath.read(corpo, "$[*].id_extintor");
		assertThat(ids).contains(posicionado).doesNotContain(semPosicao, desativado);
		List<Map<String, Object>> marcador = JsonPath.read(corpo, "$[?(@.id_extintor == '" + posicionado + "')]");
		assertThat(marcador.get(0)).containsKeys("cod_extintor", "posicao_x", "posicao_y", "situacao");
		assertThat(((Number) marcador.get(0).get("posicao_x")).doubleValue()).isEqualTo(0.4);
	}

	@Test
	void permissoes() throws Exception {
		// SIPE-31: o Inspetor também vê os extintores na planta (somente leitura).
		mockMvc.perform(get(URL).with(comoPerfil(Perfil.INSPETOR))).andExpect(status().isOk());
		mockMvc.perform(get(URL).with(comoPerfil(Perfil.ADMIN))).andExpect(status().isForbidden());
		mockMvc.perform(get(URL)).andExpect(status().isUnauthorized());
	}

	private void posicionar(String id, String x, String y) throws Exception {
		mockMvc.perform(put("/api/v1/extintores/" + id + "/posicao").with(comoPerfil(Perfil.GESTOR))
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"posicao_x\": " + x + ", \"posicao_y\": " + y + "}"))
				.andExpect(status().isOk());
	}

	private String criar() throws Exception {
		String corpo = """
				{"cod_extintor": "PL-%s", "tipo_agente": "co2", "capacidade": "6 kg", "data_fabricacao": "2025-01-01",
				 "data_ultima_inspecao": "%s", "localizacao": "Bloco M"}
				""".formatted(UUID.randomUUID().toString().substring(0, 8), LocalDate.now());
		return JsonPath.read(mockMvc.perform(post("/api/v1/extintores").with(comoPerfil(Perfil.GESTOR))
						.contentType(MediaType.APPLICATION_JSON).content(corpo))
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id_extintor");
	}
}
