package com.demo.sipe.extintores.adapter.in.web;

import static com.demo.sipe.SegurancaTeste.comoPerfil;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.UUID;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.demo.sipe.TesteIntegracao;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.jayway.jsonpath.JsonPath;

/**
 * Cada teste usa um marcador único na localização e filtra por ele (q), isolando-se dos outros testes.
 */
@TesteIntegracao
class ListagemExtintoresTests {

	private static final String URL = "/api/v1/extintores";

	@Autowired
	private MockMvc mockMvc;

	private String marcador;

	@BeforeEach
	void novoMarcador() {
		marcador = "Z" + UUID.randomUUID().toString().substring(0, 8);
	}

	@Test
	void listaPaginadaOrdenadaPorCodigoComOsCamposDaTela() throws Exception {
		for (String sufixo : new String[] { "C", "A", "B" }) {
			criar(sufixo, "agua", "2025-06-01", null, marcador + " Bloco A");
		}

		listar(b -> b.param("q", marcador).param("size", "2"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.total").value(3))
				.andExpect(jsonPath("$.pagina").value(1))
				.andExpect(jsonPath("$.tamanho").value(2))
				.andExpect(jsonPath("$.total_paginas").value(2))
				.andExpect(jsonPath("$.itens[*].cod_extintor", Matchers.contains(marcador + "-A", marcador + "-B")))
				.andExpect(jsonPath("$.itens[0].tipo_agente").value("agua"))
				.andExpect(jsonPath("$.itens[0].localizacao").value(marcador + " Bloco A"))
				.andExpect(jsonPath("$.itens[0].situacao").isString())
				.andExpect(jsonPath("$.itens[0].data_ultima_inspecao").value(LocalDate.now().toString()))
				.andExpect(jsonPath("$.itens[0].vencimentos.inspecao").isString());

		listar(b -> b.param("q", marcador).param("size", "2").param("page", "2"))
				.andExpect(jsonPath("$.itens[*].cod_extintor", Matchers.contains(marcador + "-C")));
	}

	@Test
	void filtroPorSituacaoETipo() throws Exception {
		criar("EMDIA", "agua", LocalDate.now().minusMonths(1).toString(), null, marcador);
		criar("VENC", "co2", "2020-01-01", "2021-01-01", marcador);

		listar(b -> b.param("q", marcador).param("situacao", "vencido"))
				.andExpect(jsonPath("$.total").value(1))
				.andExpect(jsonPath("$.itens[0].cod_extintor").value(marcador + "-VENC"))
				.andExpect(jsonPath("$.itens[0].situacao").value("vencido"));
		listar(b -> b.param("q", marcador).param("tipo_agente", "agua"))
				.andExpect(jsonPath("$.itens[*].cod_extintor", Matchers.contains(marcador + "-EMDIA")));
	}

	@Test
	void buscaPorTextoNaLocalizacaoOuNoCodigoSemDiferenciarMaiusculas() throws Exception {
		criar("1", "agua", "2025-06-01", null, marcador + " Bloco A, térreo");
		criar("2", "agua", "2025-06-01", null, marcador + " Bloco B");

		listar(b -> b.param("q", marcador.toLowerCase() + " bloco a"))
				.andExpect(jsonPath("$.total").value(1))
				.andExpect(jsonPath("$.itens[0].cod_extintor").value(marcador + "-1"));
		listar(b -> b.param("q", marcador + "-2"))
				.andExpect(jsonPath("$.itens[*].cod_extintor", Matchers.contains(marcador + "-2")));
		listar(b -> b.param("q", marcador + "%")).andExpect(jsonPath("$.total").value(0));
	}

	@Test
	void desativadosSoAparecemQuandoPedidos() throws Exception {
		criar("ATIVO", "agua", "2025-06-01", null, marcador);
		String desativado = criar("FORA", "agua", "2025-06-01", null, marcador);
		mockMvc.perform(post(URL + "/" + desativado + "/desativar").with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isOk());

		listar(b -> b.param("q", marcador))
				.andExpect(jsonPath("$.itens[*].cod_extintor", Matchers.contains(marcador + "-ATIVO")));
		listar(b -> b.param("q", marcador).param("ativo", "false"))
				.andExpect(jsonPath("$.itens[*].cod_extintor", Matchers.contains(marcador + "-FORA")));
		listar(b -> b.param("q", marcador).param("ativo", "todos")).andExpect(jsonPath("$.total").value(2));
	}

	@Test
	void detalheTrazTodosOsCamposEOsTresVencimentos() throws Exception {
		String id = criar("DET", "co2", "2024-01-15", "2026-05-01", marcador + " Laboratório");

		mockMvc.perform(get(URL + "/" + id).with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cod_extintor").value(marcador + "-DET"))
				.andExpect(jsonPath("$.capacidade").value("6 kg"))
				.andExpect(jsonPath("$.data_fabricacao").value("2024-01-15"))
				.andExpect(jsonPath("$.data_ultima_recarga").value("2026-05-01"))
				.andExpect(jsonPath("$.data_ultima_inspecao").value(LocalDate.now().toString()))
				.andExpect(jsonPath("$.vencimentos.recarga").value("2026-11-01"))
				.andExpect(jsonPath("$.vencimentos.teste_hidrostatico").value("2029-01-15"))
				.andExpect(jsonPath("$.vencimentos.inspecao").isString());
		mockMvc.perform(get(URL + "/" + UUID.randomUUID()).with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isNotFound());
	}

	@Test
	void filtrosInvalidosPermissoes() throws Exception {
		listar(b -> b.param("situacao", "quebrado"))
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.codigo").value("FILTRO_INVALIDO"));
		listar(b -> b.param("size", "500"))
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.codigo").value("PAGINACAO_INVALIDA"));
		mockMvc.perform(get(URL).with(comoPerfil(Perfil.INSPETOR))).andExpect(status().isForbidden());
		mockMvc.perform(get(URL).with(comoPerfil(Perfil.ADMIN))).andExpect(status().isForbidden());
	}

	private ResultActions listar(java.util.function.UnaryOperator<MockHttpServletRequestBuilder> parametros)
			throws Exception {
		return mockMvc.perform(parametros.apply(get(URL).with(comoPerfil(Perfil.GESTOR))));
	}

	private String criar(String sufixo, String tipo, String fabricacao, String recarga, String localizacao)
			throws Exception {
		String corpo = """
				{"cod_extintor": "%s-%s", "tipo_agente": "%s", "capacidade": "6 kg", "data_fabricacao": "%s",
				 "data_ultima_recarga": %s, "data_ultima_inspecao": "%s", "localizacao": "%s"}
				""".formatted(marcador, sufixo, tipo, fabricacao, recarga == null ? "null" : "\"" + recarga + "\"",
				LocalDate.now(), localizacao);
		return JsonPath.read(mockMvc.perform(post(URL).with(comoPerfil(Perfil.GESTOR))
						.contentType(MediaType.APPLICATION_JSON).content(corpo))
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id_extintor");
	}
}
