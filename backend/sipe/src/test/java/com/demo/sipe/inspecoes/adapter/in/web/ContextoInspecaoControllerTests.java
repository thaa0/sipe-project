package com.demo.sipe.inspecoes.adapter.in.web;

import static com.demo.sipe.SegurancaTeste.comoPerfil;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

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
class ContextoInspecaoControllerTests {

	private static final String URL = "/api/v1/inspecao/extintor";

	@Autowired
	private MockMvc mockMvc;

	@Test
	void porIdTrazExtintorEChecklistAtivoEmOrdem() throws Exception {
		String cod = codigoNovo();
		String id = criarExtintor(cod);
		String ativo = criarItem("Ativo " + UUID.randomUUID());
		String inativo = criarItem("Inativo " + UUID.randomUUID());
		mockMvc.perform(patch("/api/v1/checklist/itens/" + inativo + "/ativo").with(comoPerfil(Perfil.ADMIN))
				.contentType(MediaType.APPLICATION_JSON).content("{\"ativo\": false}")).andExpect(status().isOk());

		String corpo = mockMvc.perform(get(URL + "/" + id).with(comoPerfil(Perfil.INSPETOR)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id_extintor").value(id))
				.andExpect(jsonPath("$.cod_extintor").value(cod))
				.andExpect(jsonPath("$.tipo_agente").value("agua"))
				.andExpect(jsonPath("$.capacidade").value("10 L"))
				.andExpect(jsonPath("$.localizacao").value("Bloco E"))
				.andReturn().getResponse().getContentAsString();

		List<String> ids = JsonPath.read(corpo, "$.checklist[*].id_item_checklist");
		List<Integer> ordens = JsonPath.read(corpo, "$.checklist[*].ordem");
		assertThat(ids).contains(ativo).doesNotContain(inativo);
		assertThat(ordens).isSorted();
		String ativos = mockMvc.perform(get("/api/v1/checklist/itens").with(comoPerfil(Perfil.INSPETOR)))
				.andReturn().getResponse().getContentAsString();
		assertThat(ids).isEqualTo(JsonPath.read(ativos, "$[*].id_item_checklist"));
	}

	@Test
	void porCodigoDigitadoIgnoraEspacos() throws Exception {
		String cod = codigoNovo();
		String id = criarExtintor(cod);

		mockMvc.perform(get(URL).param("cod", "  " + cod + " ").with(comoPerfil(Perfil.INSPETOR)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id_extintor").value(id))
				.andExpect(jsonPath("$.checklist").isArray());
	}

	@Test
	void inexistenteOuDesativadoRetorna404() throws Exception {
		mockMvc.perform(get(URL + "/" + UUID.randomUUID()).with(comoPerfil(Perfil.INSPETOR)))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.codigo").value("EXTINTOR_NAO_ENCONTRADO"));
		mockMvc.perform(get(URL).param("cod", "NAO-EXISTE-" + UUID.randomUUID()).with(comoPerfil(Perfil.INSPETOR)))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.codigo").value("EXTINTOR_NAO_ENCONTRADO"));

		String cod = codigoNovo();
		String id = criarExtintor(cod);
		mockMvc.perform(post("/api/v1/extintores/" + id + "/desativar").with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isOk());
		mockMvc.perform(get(URL + "/" + id).with(comoPerfil(Perfil.INSPETOR)))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.codigo").value("EXTINTOR_NAO_ENCONTRADO"));
		mockMvc.perform(get(URL).param("cod", cod).with(comoPerfil(Perfil.INSPETOR)))
				.andExpect(status().isNotFound());
	}

	@ParameterizedTest
	@ValueSource(strings = { "ADMIN", "GESTOR" })
	void soInspetorAbreOFormulario(Perfil perfil) throws Exception {
		String id = criarExtintor(codigoNovo());
		mockMvc.perform(get(URL + "/" + id).with(comoPerfil(perfil))).andExpect(status().isForbidden());
		mockMvc.perform(get(URL).param("cod", "X").with(comoPerfil(perfil))).andExpect(status().isForbidden());
	}

	@Test
	void semSessaoRetorna401() throws Exception {
		mockMvc.perform(get(URL + "/" + UUID.randomUUID())).andExpect(status().isUnauthorized());
	}

	private static String codigoNovo() {
		return "IN-" + UUID.randomUUID().toString().substring(0, 8);
	}

	private String criarExtintor(String cod) throws Exception {
		String corpo = """
				{"cod_extintor": "%s", "tipo_agente": "agua", "capacidade": "10 L", "data_fabricacao": "2025-01-01",
				 "data_ultima_inspecao": "%s", "localizacao": "Bloco E"}
				""".formatted(cod, LocalDate.now());
		return JsonPath.read(mockMvc.perform(post("/api/v1/extintores").with(comoPerfil(Perfil.GESTOR))
						.contentType(MediaType.APPLICATION_JSON).content(corpo))
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id_extintor");
	}

	private String criarItem(String descricao) throws Exception {
		return JsonPath.read(mockMvc.perform(post("/api/v1/checklist/itens").with(comoPerfil(Perfil.ADMIN))
						.contentType(MediaType.APPLICATION_JSON).content("{\"descricao\": \"" + descricao + "\"}"))
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(),
				"$.id_item_checklist");
	}
}
