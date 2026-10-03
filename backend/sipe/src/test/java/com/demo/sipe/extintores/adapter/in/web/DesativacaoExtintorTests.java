package com.demo.sipe.extintores.adapter.in.web;

import static com.demo.sipe.SegurancaTeste.comoPerfil;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.demo.sipe.TesteIntegracao;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.jayway.jsonpath.JsonPath;

@TesteIntegracao
class DesativacaoExtintorTests {

	private static final String URL = "/api/v1/extintores";

	@Autowired
	private MockMvc mockMvc;

	@Test
	void desativaSemApagarEDeNovoEIdempotente() throws Exception {
		String id = criar();

		mockMvc.perform(post(URL + "/" + id + "/desativar").with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.ativo").value(false))
				.andExpect(jsonPath("$.id_extintor").value(id));
		mockMvc.perform(post(URL + "/" + id + "/desativar").with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.ativo").value(false));

		// Nada foi apagado: o extintor continua consultável, com seus dados e o mesmo QR.
		mockMvc.perform(get(URL + "/" + id).with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.ativo").value(false))
				.andExpect(jsonPath("$.localizacao").value("Bloco D"));
		mockMvc.perform(get(URL + "/" + id + "/qrcode").with(comoPerfil(Perfil.GESTOR))).andExpect(status().isOk());
	}

	@Test
	void inexistenteRetorna404EInspetorRecebe403() throws Exception {
		mockMvc.perform(post(URL + "/" + UUID.randomUUID() + "/desativar").with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.codigo").value("EXTINTOR_NAO_ENCONTRADO"));
		mockMvc.perform(post(URL + "/" + criar() + "/desativar").with(comoPerfil(Perfil.INSPETOR)))
				.andExpect(status().isForbidden());
	}

	private String criar() throws Exception {
		String corpo = """
				{"cod_extintor": "DS-%s", "tipo_agente": "agua", "capacidade": "10 L", "data_fabricacao": "2025-01-01",
				 "data_ultima_inspecao": "%s", "localizacao": "Bloco D"}
				""".formatted(UUID.randomUUID().toString().substring(0, 8), LocalDate.now());
		return JsonPath.read(mockMvc.perform(post(URL).with(comoPerfil(Perfil.GESTOR))
						.contentType(MediaType.APPLICATION_JSON).content(corpo))
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id_extintor");
	}
}
