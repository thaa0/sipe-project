package com.demo.sipe.checklist.adapter.in.web;

import static com.demo.sipe.SegurancaTeste.comoPerfil;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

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
class ChecklistControllerTests {

	private static final String URL = "/api/v1/checklist/itens";

	@Autowired
	private MockMvc mockMvc;

	@ParameterizedTest
	@ValueSource(strings = { "ADMIN", "GESTOR" })
	void adminEGestorCriamItemAtivoNoFimDaLista(Perfil perfil) throws Exception {
		String descricao = "Item " + UUID.randomUUID();

		String corpo = criar(perfil, descricao)
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.descricao").value(descricao))
				.andExpect(jsonPath("$.ativo").value(true))
				.andExpect(jsonPath("$.id_item_checklist").isString())
				.andExpect(jsonPath("$.criado_em").isString())
				.andReturn().getResponse().getContentAsString();

		String lista = listar(Perfil.GESTOR, false);
		List<String> todos = descricoes(lista);
		List<Integer> ordens = JsonPath.read(lista, "$[*].ordem");
		assertThat(todos.get(todos.size() - 1)).isEqualTo(descricao);
		assertThat((Integer) JsonPath.read(corpo, "$.ordem")).isEqualTo(Collections.max(ordens));
	}

	@Test
	void editarDescricao() throws Exception {
		String id = id(criar(Perfil.ADMIN, "Pintura"));

		mockMvc.perform(put(URL + "/" + id).with(comoPerfil(Perfil.GESTOR)).contentType(MediaType.APPLICATION_JSON)
						.content("{\"descricao\": \"  Pintura sem corrosão  \"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.descricao").value("Pintura sem corrosão"));
	}

	@Test
	void reordenarPersisteEInspetorRecebeNaNovaOrdem() throws Exception {
		criar(Perfil.ADMIN, "Reordenar A");
		criar(Perfil.ADMIN, "Reordenar B");
		List<String> ids = ids(listar(Perfil.ADMIN, true));
		List<String> invertida = new ArrayList<>(ids);
		Collections.reverse(invertida);

		reordenar(invertida).andExpect(status().isNoContent());

		String doInspetor = listar(Perfil.INSPETOR, true);
		assertThat(ids(doInspetor)).isEqualTo(invertida);
		List<Integer> ordens = JsonPath.read(doInspetor, "$[*].ordem");
		assertThat(ordens).isSorted();
	}

	@Test
	void reordenarComListaIncompletaOuIdEstranhoRetorna422() throws Exception {
		criar(Perfil.ADMIN, "Ordem 1");
		criar(Perfil.ADMIN, "Ordem 2");
		List<String> ids = ids(listar(Perfil.ADMIN, true));

		reordenar(ids.subList(1, ids.size()))
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.codigo").value("ORDEM_INVALIDA"));
		List<String> comEstranho = new ArrayList<>(ids);
		comEstranho.add(UUID.randomUUID().toString());
		reordenar(comEstranho).andExpect(status().isUnprocessableContent());
	}

	@Test
	void desativadoSomeParaOInspetorMasContinuaNaListaCompletaEPodeVoltar() throws Exception {
		String id = id(criar(Perfil.ADMIN, "Sinalização"));

		situacao(Perfil.GESTOR, id, false)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.ativo").value(false));
		assertThat(ids(listar(Perfil.INSPETOR, true))).doesNotContain(id);
		assertThat(ids(listar(Perfil.ADMIN, false))).contains(id);

		situacao(Perfil.ADMIN, id, true).andExpect(jsonPath("$.ativo").value(true));
		List<String> ativos = ids(listar(Perfil.INSPETOR, true));
		assertThat(ativos.get(ativos.size() - 1)).isEqualTo(id);
	}

	@Test
	void inspetorVeSoAtivosEmOrdemEPedirInativosRetorna403() throws Exception {
		criar(Perfil.ADMIN, "Visível ao inspetor");

		String corpo = mockMvc.perform(get(URL).with(comoPerfil(Perfil.INSPETOR)))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		List<Boolean> ativos = JsonPath.read(corpo, "$[*].ativo");
		assertThat(ativos).isNotEmpty().containsOnly(true);
		List<Integer> ordens = JsonPath.read(corpo, "$[*].ordem");
		assertThat(ordens).isSorted();

		mockMvc.perform(get(URL).param("somente_ativos", "false").with(comoPerfil(Perfil.INSPETOR)))
				.andExpect(status().isForbidden());
	}

	@Test
	void inspetorNaoCriaNaoEditaNaoReordenaNaoDesativa() throws Exception {
		String id = id(criar(Perfil.ADMIN, "Protegido"));

		criar(Perfil.INSPETOR, "Tentativa").andExpect(status().isForbidden());
		mockMvc.perform(put(URL + "/" + id).with(comoPerfil(Perfil.INSPETOR)).contentType(MediaType.APPLICATION_JSON)
						.content("{\"descricao\": \"x\"}"))
				.andExpect(status().isForbidden());
		mockMvc.perform(put(URL + "/ordem").with(comoPerfil(Perfil.INSPETOR)).contentType(MediaType.APPLICATION_JSON)
						.content("{\"ids_em_ordem\": []}"))
				.andExpect(status().isForbidden());
		situacao(Perfil.INSPETOR, id, false).andExpect(status().isForbidden());
	}

	@Test
	void descricaoVaziaOuItemInexistente() throws Exception {
		criar(Perfil.ADMIN, "   ")
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.codigo").value("DESCRICAO_INVALIDA"));
		criar(Perfil.ADMIN, "x".repeat(201)).andExpect(status().isUnprocessableContent());
		situacao(Perfil.ADMIN, UUID.randomUUID().toString(), false)
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.codigo").value("ITEM_NAO_ENCONTRADO"));
		mockMvc.perform(patch(URL + "/" + UUID.randomUUID() + "/ativo").with(comoPerfil(Perfil.ADMIN))
						.contentType(MediaType.APPLICATION_JSON).content("{}"))
				.andExpect(status().isUnprocessableContent());
	}

	@Test
	void semTokenRetorna401() throws Exception {
		mockMvc.perform(get(URL)).andExpect(status().isUnauthorized());
	}

	// Apoio

	private ResultActions criar(Perfil perfil, String descricao) throws Exception {
		return mockMvc.perform(post(URL).with(comoPerfil(perfil)).contentType(MediaType.APPLICATION_JSON)
				.content("{\"descricao\": \"" + descricao + "\"}"));
	}

	private String listar(Perfil perfil, boolean somenteAtivos) throws Exception {
		return mockMvc.perform(get(URL).param("somente_ativos", String.valueOf(somenteAtivos)).with(comoPerfil(perfil)))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
	}

	private ResultActions reordenar(List<String> ids) throws Exception {
		String lista = ids.stream().map(i -> "\"" + i + "\"").collect(Collectors.joining(","));
		return mockMvc.perform(put(URL + "/ordem").with(comoPerfil(Perfil.GESTOR))
				.contentType(MediaType.APPLICATION_JSON).content("{\"ids_em_ordem\": [" + lista + "]}"));
	}

	private ResultActions situacao(Perfil perfil, String id, boolean ativo) throws Exception {
		return mockMvc.perform(patch(URL + "/" + id + "/ativo").with(comoPerfil(perfil))
				.contentType(MediaType.APPLICATION_JSON).content("{\"ativo\": " + ativo + "}"));
	}

	private static String id(ResultActions criacao) throws Exception {
		return JsonPath.read(criacao.andReturn().getResponse().getContentAsString(), "$.id_item_checklist");
	}

	private static List<String> ids(String json) {
		return JsonPath.read(json, "$[*].id_item_checklist");
	}

	private static List<String> descricoes(String json) {
		return JsonPath.read(json, "$[*].descricao");
	}
}
