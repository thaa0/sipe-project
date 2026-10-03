package com.demo.sipe.extintores.adapter.in.web;

import static com.demo.sipe.SegurancaTeste.comoPerfil;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.demo.sipe.TesteIntegracao;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.jayway.jsonpath.JsonPath;

@TesteIntegracao
class EdicaoExtintorTests {

	private static final String URL = "/api/v1/extintores";
	private static final String HOJE = LocalDate.now().toString();

	@Autowired
	private MockMvc mockMvc;

	@Test
	void editarLocalizacaoMantemOMesmoId() throws Exception {
		String cod = codUnico();
		String id = criar(cod, "2026-01-01");

		editar(id, corpo(cod, "co2", "2025-01-01", "2026-01-01", "Bloco C, sala 12"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id_extintor").value(id))
				.andExpect(jsonPath("$.localizacao").value("Bloco C, sala 12"));
	}

	@Test
	void codigoDeOutroExtintorRetorna409() throws Exception {
		String codOutro = codUnico();
		criar(codOutro, null);
		String cod = codUnico();
		String id = criar(cod, null);

		editar(id, corpo(codOutro, "co2", "2025-01-01", null, "Bloco A"))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.codigo").value("COD_EXTINTOR_DUPLICADO"));
		editar(id, corpo(cod, "co2", "2025-01-01", null, "Bloco A")).andExpect(status().isOk());
	}

	@Test
	void alterarAUltimaRecargaRecalculaVencimentosESituacao() throws Exception {
		String cod = codUnico();
		String id = criar(cod, null);
		String recarga = LocalDate.now().minusMonths(1).toString();

		editar(id, corpo(cod, "co2", "2020-01-01", recarga, "Bloco A"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.vencimentos.recarga").value(LocalDate.parse(recarga).plusMonths(6).toString()))
				.andExpect(jsonPath("$.situacao").value("vencido"));

		editar(id, corpo(cod, "co2", LocalDate.now().minusYears(1).toString(), recarga, "Bloco A"))
				.andExpect(jsonPath("$.situacao").value("em_dia"));
	}

	@Test
	void validacoesPermissaoEInexistente() throws Exception {
		String id = criar(codUnico(), null);

		editar(id, "{\"cod_extintor\": \"\"}")
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.codigo").value("DADOS_INVALIDOS"));
		editar(UUID.randomUUID().toString(), corpo(codUnico(), "agua", "2025-01-01", null, "Bloco A"))
				.andExpect(status().isNotFound());
		mockMvc.perform(put(URL + "/" + id).with(comoPerfil(Perfil.INSPETOR)).contentType(MediaType.APPLICATION_JSON)
						.content(corpo(codUnico(), "agua", "2025-01-01", null, "Bloco A")))
				.andExpect(status().isForbidden());
	}

	private String criar(String cod, String recarga) throws Exception {
		String corpo = mockMvc.perform(post(URL).with(comoPerfil(Perfil.GESTOR)).contentType(MediaType.APPLICATION_JSON)
						.content(corpo(cod, "co2", "2025-01-01", recarga, "Bloco A")))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		return JsonPath.read(corpo, "$.id_extintor");
	}

	private ResultActions editar(String id, String corpo) throws Exception {
		return mockMvc.perform(put(URL + "/" + id).with(comoPerfil(Perfil.GESTOR))
				.contentType(MediaType.APPLICATION_JSON).content(corpo));
	}

	private static String corpo(String cod, String tipo, String fabricacao, String recarga, String localizacao) {
		return """
				{"cod_extintor": "%s", "tipo_agente": "%s", "capacidade": "6 kg", "data_fabricacao": "%s",
				 "data_ultima_recarga": %s, "data_ultima_inspecao": "%s", "localizacao": "%s"}
				""".formatted(cod, tipo, fabricacao, recarga == null ? "null" : "\"" + recarga + "\"", HOJE, localizacao);
	}

	private static String codUnico() {
		return "ED-" + UUID.randomUUID().toString().substring(0, 8);
	}
}
