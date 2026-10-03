package com.demo.sipe.ocorrencias.adapter.in.web;

import static com.demo.sipe.SegurancaTeste.comoPerfil;
import static com.demo.sipe.SegurancaTeste.comoUsuario;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.awt.Color;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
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
class OcorrenciasControllerTests {

	private static final String URL = "/api/v1/ocorrencias";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private JdbcTemplate jdbc;

	private UUID gestor;
	private UUID inspetor;
	private String extintor;

	@BeforeEach
	void preparar() throws Exception {
		gestor = criarUsuario("/api/v1/gestores", Perfil.ADMIN);
		inspetor = criarUsuario("/api/v1/inspetores", Perfil.GESTOR);
		extintor = criarExtintor();
	}

	@Test
	void usoEmergencialDeixaPendenteDeRecarga() throws Exception {
		registrar(inspetor, Perfil.INSPETOR, "uso_emergencial", "Usado no princípio de incêndio", null)
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id_ocorrencia").isNotEmpty());

		consultarExtintor().andExpect(jsonPath("$.situacao").value("pendente_recarga"))
				.andExpect(jsonPath("$.ativo").value(true));
		assertThat(jdbc.queryForObject("select usuario_id from ocorrencia where extintor_id = ?::uuid", UUID.class,
				extintor)).isEqualTo(inspetor);
	}

	@Test
	void danoComFotoDe500KbGuardaAFoto() throws Exception {
		byte[] foto = Arrays.copyOf(Imagens.jpeg(Color.GRAY), 500 * 1024);

		String id = JsonPath.read(registrar(gestor, Perfil.GESTOR, "dano", "Mangueira rachada", foto)
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id_ocorrencia");

		Map<String, Object> linha = jdbc.queryForMap(
				"select tipo, foto, foto_mime from ocorrencia where id_ocorrencia = ?::uuid", id);
		assertThat(linha.get("tipo")).isEqualTo("dano");
		assertThat((byte[]) linha.get("foto")).isEqualTo(foto);
		assertThat(linha.get("foto_mime")).isEqualTo("image/jpeg");
		consultarExtintor().andExpect(jsonPath("$.situacao").value("em_dia"));
	}

	@Test
	void extravioOuFurtoDesativaOExtintor() throws Exception {
		registrar(gestor, Perfil.GESTOR, "extravio_furto", "Sumiu do corredor", null)
				.andExpect(status().isCreated());

		consultarExtintor().andExpect(jsonPath("$.ativo").value(false));
		mockMvc.perform(get("/api/v1/inspecao/extintor/" + extintor).with(comoUsuario(inspetor, Perfil.INSPETOR)))
				.andExpect(status().isNotFound());
		registrar(inspetor, Perfil.INSPETOR, "dano", "Nova ocorrência", null).andExpect(status().isNotFound());
	}

	@Test
	void outroNaoAlteraOExtintor() throws Exception {
		registrar(inspetor, Perfil.INSPETOR, "outro", "Placa de sinalização caída", null)
				.andExpect(status().isCreated());

		consultarExtintor().andExpect(jsonPath("$.situacao").value("em_dia"))
				.andExpect(jsonPath("$.ativo").value(true));
	}

	@Test
	void recargaInformadaNaInspecaoTiraDePendente() throws Exception {
		mockMvc.perform(post("/api/v1/checklist/itens").with(comoPerfil(Perfil.ADMIN))
				.contentType(MediaType.APPLICATION_JSON).content("{\"descricao\": \"Lacre " + UUID.randomUUID() + "\"}"))
				.andExpect(status().isCreated());
		registrar(inspetor, Perfil.INSPETOR, "uso_emergencial", "Usado", null).andExpect(status().isCreated());

		String contexto = mockMvc.perform(get("/api/v1/inspecao/extintor/" + extintor)
				.with(comoUsuario(inspetor, Perfil.INSPETOR))).andReturn().getResponse().getContentAsString();
		List<String> itens = JsonPath.read(contexto, "$.checklist[*].id_item_checklist");
		String respostas = itens.stream().map(i -> "{\"item_checklist_id\": \"" + i + "\", \"status\": \"conforme\"}")
				.collect(Collectors.joining(","));
		String dados = """
				{"extintor_id": "%s", "data_inspecao": "%s", "recarga_realizada_em": "%s", "itens": [%s]}
				""".formatted(extintor, OffsetDateTime.now(), LocalDate.now(), respostas);
		mockMvc.perform(multipart("/api/v1/inspecoes").file(parte(dados)).with(comoUsuario(inspetor, Perfil.INSPETOR)))
				.andExpect(status().isCreated());

		consultarExtintor().andExpect(jsonPath("$.situacao").value("em_dia"));
	}

	@Test
	void descricaoVaziaOuTipoInvalidoRetorna422() throws Exception {
		registrar(gestor, Perfil.GESTOR, "uso_emergencial", "   ", null)
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.codigo").value("DADOS_INVALIDOS"))
				.andExpect(jsonPath("$.detalhes[0].campo").value("descricao"));
		registrar(gestor, Perfil.GESTOR, "quebrado", "Texto", null)
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.detalhes[0].campo").value("tipo"));
		mockMvc.perform(multipart(URL).file(parte("não é json")).with(comoUsuario(gestor, Perfil.GESTOR)))
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.detalhes[0].campo").value("dados"));
		assertThat(ocorrencias()).isZero();
	}

	@Test
	void fotoInvalidaRetorna422ENadaMuda() throws Exception {
		registrar(inspetor, Perfil.INSPETOR, "uso_emergencial", "Usado", Imagens.png(Color.RED))
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.codigo").value("FOTO_INVALIDA"));
		registrar(inspetor, Perfil.INSPETOR, "uso_emergencial", "Usado",
				Arrays.copyOf(Imagens.jpeg(Color.RED), 1024 * 1024 + 1))
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.codigo").value("FOTO_INVALIDA"));

		assertThat(ocorrencias()).isZero();
		consultarExtintor().andExpect(jsonPath("$.situacao").value("em_dia"));
	}

	@Test
	void extintorInexistenteOuDesativadoRetorna404() throws Exception {
		mockMvc.perform(post("/api/v1/extintores/" + extintor + "/desativar").with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isOk());
		registrar(gestor, Perfil.GESTOR, "dano", "Texto", null)
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.codigo").value("EXTINTOR_NAO_ENCONTRADO"));

		extintor = UUID.randomUUID().toString();
		registrar(gestor, Perfil.GESTOR, "dano", "Texto", null).andExpect(status().isNotFound());
	}

	@Test
	void adminNaoRegistraESemSessaoRetorna401() throws Exception {
		mockMvc.perform(multipart(URL).file(parte("{}")).with(comoPerfil(Perfil.ADMIN)))
				.andExpect(status().isForbidden());
		mockMvc.perform(multipart(URL).file(parte("{}"))).andExpect(status().isUnauthorized());
	}

	private ResultActions registrar(UUID usuario, Perfil perfil, String tipo, String descricao, byte[] foto)
			throws Exception {
		String dados = """
				{"extintor_id": "%s", "tipo": "%s", "descricao": "%s"}
				""".formatted(extintor, tipo, descricao);
		var requisicao = multipart(URL).file(parte(dados));
		if (foto != null) {
			requisicao.file(new MockMultipartFile("foto", "foto.jpg", "image/jpeg", foto));
		}
		return mockMvc.perform(requisicao.with(comoUsuario(usuario, perfil)));
	}

	private static MockMultipartFile parte(String json) {
		return new MockMultipartFile("dados", "", MediaType.APPLICATION_JSON_VALUE, json.getBytes());
	}

	private ResultActions consultarExtintor() throws Exception {
		return mockMvc.perform(get("/api/v1/extintores/" + extintor).with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isOk());
	}

	private Integer ocorrencias() {
		return jdbc.queryForObject("select count(*) from ocorrencia where extintor_id = ?::uuid", Integer.class,
				extintor);
	}

	private UUID criarUsuario(String url, Perfil solicitante) throws Exception {
		String corpo = """
				{"nome": "Usuário Ocorrência", "email": "oc-%s@ifba.edu.br", "senha": "senha-forte-1"}
				""".formatted(UUID.randomUUID());
		return UUID.fromString(JsonPath.read(mockMvc.perform(post(url).with(comoPerfil(solicitante))
						.contentType(MediaType.APPLICATION_JSON).content(corpo))
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id_usuario"));
	}

	private String criarExtintor() throws Exception {
		String corpo = """
				{"cod_extintor": "OC-%s", "tipo_agente": "co2", "capacidade": "6 kg", "data_fabricacao": "%s",
				 "data_ultima_recarga": "%s", "data_ultima_inspecao": "%s", "localizacao": "Bloco O"}
				""".formatted(UUID.randomUUID().toString().substring(0, 8), LocalDate.now().minusYears(1),
				LocalDate.now().minusMonths(1), LocalDate.now());
		return JsonPath.read(mockMvc.perform(post("/api/v1/extintores").with(comoPerfil(Perfil.GESTOR))
						.contentType(MediaType.APPLICATION_JSON).content(corpo))
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id_extintor");
	}
}
