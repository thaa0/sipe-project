package com.demo.sipe.inspecoes.adapter.in.web;

import static com.demo.sipe.SegurancaTeste.comoPerfil;
import static com.demo.sipe.SegurancaTeste.comoUsuario;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.awt.Color;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import com.demo.sipe.Imagens;
import com.demo.sipe.TesteIntegracao;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.jayway.jsonpath.JsonPath;

@TesteIntegracao
class HistoricoInspecoesTests {

	private static final OffsetDateTime AGORA = OffsetDateTime.now(ZoneOffset.ofHours(-3)).withNano(0);

	@Autowired
	private MockMvc mockMvc;

	private UUID inspetor;
	private String nomeInspetor;
	private String extintor;

	@BeforeEach
	void preparar() throws Exception {
		nomeInspetor = "Inspetora " + UUID.randomUUID().toString().substring(0, 6);
		String corpo = """
				{"nome": "%s", "email": "hist-%s@ifba.edu.br", "senha": "senha-forte-1"}
				""".formatted(nomeInspetor, UUID.randomUUID());
		inspetor = UUID.fromString(JsonPath.read(mockMvc.perform(post("/api/v1/inspetores")
						.with(comoPerfil(Perfil.GESTOR)).contentType(MediaType.APPLICATION_JSON).content(corpo))
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id_usuario"));
		criarItem("Item histórico " + UUID.randomUUID());
		extintor = criarExtintor();
	}

	@Test
	void listaDaMaisRecenteParaAMaisAntigaComInspetorEStatus() throws Exception {
		String antiga = registrar(AGORA.minusDays(2), "conforme", null);
		String recente = registrar(AGORA, "nao_conforme", null);
		String meio = registrar(AGORA.minusDays(1), "conforme", null);

		String corpo = mockMvc.perform(get(historico()).with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.extintor.id_extintor").value(extintor))
				.andExpect(jsonPath("$.extintor.cod_extintor").isNotEmpty())
				.andExpect(jsonPath("$.total").value(3))
				.andExpect(jsonPath("$.itens[0].inspetor.nome").value(nomeInspetor))
				.andExpect(jsonPath("$.itens[0].status_geral").value("nao_conforme"))
				.andExpect(jsonPath("$.itens[0].itens").doesNotExist())
				.andReturn().getResponse().getContentAsString();
		assertThat(JsonPath.<List<String>>read(corpo, "$.itens[*].id_inspecao")).containsExactly(recente, meio, antiga);
		assertThat(OffsetDateTime.parse(JsonPath.read(corpo, "$.itens[0].data_inspecao"))).isEqualTo(AGORA);

		mockMvc.perform(get(historico()).param("page", "2").param("size", "2").with(comoPerfil(Perfil.INSPETOR)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens.length()").value(1))
				.andExpect(jsonPath("$.itens[0].id_inspecao").value(antiga))
				.andExpect(jsonPath("$.pagina").value(2))
				.andExpect(jsonPath("$.total_paginas").value(2));
	}

	@Test
	void detalheMostraTextoDaEpocaMesmoComItemEditado() throws Exception {
		String item = criarItem("Texto da época " + UUID.randomUUID());
		String original = descricaoAtual(item);
		String id = registrar(AGORA, "conforme", null);
		mockMvc.perform(put("/api/v1/checklist/itens/" + item).with(comoPerfil(Perfil.ADMIN))
				.contentType(MediaType.APPLICATION_JSON).content("{\"descricao\": \"Texto novo " + UUID.randomUUID()
						+ "\"}"))
				.andExpect(status().isOk());

		String corpo = mockMvc.perform(get("/api/v1/inspecoes/" + id).with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id_inspecao").value(id))
				.andExpect(jsonPath("$.extintor.id_extintor").value(extintor))
				.andExpect(jsonPath("$.extintor.cod_extintor").isNotEmpty())
				.andExpect(jsonPath("$.inspetor.nome").value(nomeInspetor))
				.andExpect(jsonPath("$.status_geral").value("conforme"))
				.andExpect(jsonPath("$.observacao_geral").value("Histórico"))
				.andExpect(jsonPath("$.recarga_realizada_em").value(AGORA.toLocalDate().toString()))
				.andExpect(jsonPath("$.tem_foto").value(false))
				.andReturn().getResponse().getContentAsString();

		assertThat(JsonPath.<List<String>>read(corpo, "$.itens[?(@.id_item_checklist == '" + item
				+ "')].descricao_item")).containsExactly(original);
		String checklist = mockMvc.perform(get("/api/v1/checklist/itens").with(comoPerfil(Perfil.ADMIN))
				.param("somente_ativos", "false")).andReturn().getResponse().getContentAsString();
		List<String> ordemAtual = JsonPath.read(checklist, "$[*].id_item_checklist");
		List<String> ordemDetalhe = JsonPath.read(corpo, "$.itens[*].id_item_checklist");
		assertThat(ordemDetalhe).isEqualTo(ordemAtual.stream().filter(ordemDetalhe::contains).toList());
	}

	@Test
	void fotoAnexaPodeSerVista() throws Exception {
		byte[] jpeg = Imagens.jpeg(Color.MAGENTA);
		String comFoto = registrar(AGORA, "conforme", jpeg);
		String semFoto = registrar(AGORA, "conforme", null);

		mockMvc.perform(get("/api/v1/inspecoes/" + comFoto).with(comoPerfil(Perfil.INSPETOR)))
				.andExpect(jsonPath("$.tem_foto").value(true));
		mockMvc.perform(get("/api/v1/inspecoes/" + comFoto + "/foto").with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isOk())
				.andExpect(content().contentType(MediaType.IMAGE_JPEG))
				.andExpect(header().string("Cache-Control", "max-age=86400, private"))
				.andExpect(content().bytes(jpeg));
		mockMvc.perform(get("/api/v1/inspecoes/" + semFoto + "/foto").with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.codigo").value("FOTO_NAO_ENCONTRADA"));
	}

	@Test
	void historicoContinuaDepoisDeDesativarOExtintor() throws Exception {
		String id = registrar(AGORA, "conforme", null);
		mockMvc.perform(post("/api/v1/extintores/" + extintor + "/desativar").with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isOk());

		mockMvc.perform(get(historico()).with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens[0].id_inspecao").value(id));
		mockMvc.perform(get("/api/v1/inspecoes/" + id).with(comoPerfil(Perfil.GESTOR))).andExpect(status().isOk());
	}

	@Test
	void inexistenteRetorna404() throws Exception {
		mockMvc.perform(get("/api/v1/extintores/" + UUID.randomUUID() + "/inspecoes").with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.codigo").value("EXTINTOR_NAO_ENCONTRADO"));
		mockMvc.perform(get("/api/v1/inspecoes/" + UUID.randomUUID()).with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.codigo").value("INSPECAO_NAO_ENCONTRADA"));
		mockMvc.perform(get("/api/v1/inspecoes/" + UUID.randomUUID() + "/foto").with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isNotFound());
	}

	@Test
	void adminNaoConsultaESemSessaoRetorna401() throws Exception {
		String id = registrar(AGORA, "conforme", null);
		for (String url : List.of(historico(), "/api/v1/inspecoes/" + id, "/api/v1/inspecoes/" + id + "/foto")) {
			mockMvc.perform(get(url).with(comoPerfil(Perfil.ADMIN))).andExpect(status().isForbidden());
			mockMvc.perform(get(url)).andExpect(status().isUnauthorized());
		}
	}

	@Test
	void inspecaoSalvaNaoTemEdicao() throws Exception {
		String id = registrar(AGORA, "conforme", null);
		mockMvc.perform(put("/api/v1/inspecoes/" + id).with(comoUsuario(inspetor, Perfil.INSPETOR))
				.contentType(MediaType.APPLICATION_JSON).content("{}"))
				.andExpect(status().isMethodNotAllowed());
	}

	private String historico() {
		return "/api/v1/extintores/" + extintor + "/inspecoes";
	}

	/** Responde todos os itens ativos com o status informado; recarga = data da inspeção. */
	private String registrar(OffsetDateTime data, String status, byte[] foto) throws Exception {
		String contexto = mockMvc.perform(get("/api/v1/inspecao/extintor/" + extintor)
				.with(comoUsuario(inspetor, Perfil.INSPETOR))).andReturn().getResponse().getContentAsString();
		List<String> ids = JsonPath.read(contexto, "$.checklist[*].id_item_checklist");
		String itens = ids.stream().map(i -> "{\"item_checklist_id\": \"%s\", \"status\": \"%s\"}".formatted(i, status))
				.collect(Collectors.joining(","));
		String dados = """
				{"extintor_id": "%s", "data_inspecao": "%s", "observacao_geral": "Histórico",
				 "recarga_realizada_em": "%s", "itens": [%s]}
				""".formatted(extintor, data, data.toLocalDate(), itens);
		var requisicao = multipart("/api/v1/inspecoes")
				.file(new MockMultipartFile("dados", "", MediaType.APPLICATION_JSON_VALUE, dados.getBytes()));
		if (foto != null) {
			requisicao.file(new MockMultipartFile("foto", "foto.jpg", "image/jpeg", foto));
		}
		return JsonPath.read(mockMvc.perform(requisicao.with(comoUsuario(inspetor, Perfil.INSPETOR)))
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id_inspecao");
	}

	private String descricaoAtual(String item) throws Exception {
		String corpo = mockMvc.perform(get("/api/v1/checklist/itens").with(comoPerfil(Perfil.ADMIN)))
				.andReturn().getResponse().getContentAsString();
		return JsonPath.<List<String>>read(corpo, "$[?(@.id_item_checklist == '" + item + "')].descricao").get(0);
	}

	private String criarExtintor() throws Exception {
		String corpo = """
				{"cod_extintor": "HI-%s", "tipo_agente": "po_quimico", "capacidade": "4 kg",
				 "data_fabricacao": "%s", "data_ultima_inspecao": "%s", "localizacao": "Bloco H"}
				""".formatted(UUID.randomUUID().toString().substring(0, 8), LocalDate.now().minusYears(1),
				LocalDate.now().minusDays(10));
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
