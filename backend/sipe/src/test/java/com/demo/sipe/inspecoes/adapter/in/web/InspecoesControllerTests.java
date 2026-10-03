package com.demo.sipe.inspecoes.adapter.in.web;

import static com.demo.sipe.SegurancaTeste.comoPerfil;
import static com.demo.sipe.SegurancaTeste.comoUsuario;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.in;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.awt.Color;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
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
class InspecoesControllerTests {

	private static final String URL = "/api/v1/inspecoes";
	private static final LocalDate HOJE = LocalDate.now(ZoneOffset.ofHours(-3));

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private JdbcTemplate jdbc;

	private UUID inspetor;

	@BeforeEach
	void criarInspetor() throws Exception {
		String corpo = """
				{"nome": "Inspetor SIPE-21", "email": "insp-%s@ifba.edu.br", "senha": "senha-forte-1"}
				""".formatted(UUID.randomUUID());
		inspetor = UUID.fromString(JsonPath.read(mockMvc.perform(post("/api/v1/inspetores")
						.with(comoPerfil(Perfil.GESTOR)).contentType(MediaType.APPLICATION_JSON).content(corpo))
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id_usuario"));
		criarItem("Lacre intacto " + UUID.randomUUID());
	}

	@Test
	void registraEAtualizaUltimaInspecaoDoExtintor() throws Exception {
		String extintor = criarExtintor(HOJE.minusYears(1), HOJE.minusDays(30));

		registrar(extintor, respostas(extintor, "conforme"), null)
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id_inspecao").isNotEmpty())
				.andExpect(jsonPath("$.status_geral").value("conforme"));

		consultarExtintor(extintor)
				.andExpect(jsonPath("$.data_ultima_inspecao").value(HOJE.toString()));
		assertThat(jdbc.queryForObject("select inspetor_id from inspecao where extintor_id = ?::uuid", UUID.class,
				extintor)).isEqualTo(inspetor);
	}

	@Test
	void itemNaoConformeDeixaStatusGeralNaoConforme() throws Exception {
		String extintor = criarExtintor(HOJE.minusYears(1), HOJE);
		List<Map<String, String>> respostas = respostas(extintor, "conforme");
		respostas.get(0).put("status", "nao_conforme");
		respostas.get(0).put("observacao", "Lacre rompido");

		registrar(extintor, respostas, null)
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.status_geral").value("nao_conforme"));
	}

	@Test
	void inspecaoMaisAntigaNaoRetrocedeAData() throws Exception {
		String extintor = criarExtintor(HOJE.minusYears(1), HOJE);

		registrar(extintor, respostas(extintor, "conforme"), null, OffsetDateTime.now().minusDays(10), Map.of())
				.andExpect(status().isCreated());

		consultarExtintor(extintor).andExpect(jsonPath("$.data_ultima_inspecao").value(HOJE.toString()));
	}

	@Test
	void recargaETesteInformadosAtualizamExtintorERecalculamSituacao() throws Exception {
		String extintor = criarExtintor(HOJE.minusYears(2), HOJE);
		consultarExtintor(extintor).andExpect(jsonPath("$.situacao").value("vencido"));

		registrar(extintor, respostas(extintor, "conforme"), null, OffsetDateTime.now(),
				Map.of("recarga_realizada_em", HOJE.toString(), "teste_hidrostatico_realizado_em",
						HOJE.minusDays(1).toString()))
				.andExpect(status().isCreated());

		consultarExtintor(extintor)
				.andExpect(jsonPath("$.data_ultima_recarga").value(HOJE.toString()))
				.andExpect(jsonPath("$.data_ultimo_teste_hidrostatico").value(HOJE.minusDays(1).toString()))
				.andExpect(jsonPath("$.situacao").value("em_dia"));
	}

	@Test
	void guardaTextoDoItemDaEpoca() throws Exception {
		String extintor = criarExtintor(HOJE.minusYears(1), HOJE);
		String item = criarItem("Texto original " + UUID.randomUUID());
		String original = jdbc.queryForObject("select descricao from item_checklist where id_item_checklist = ?::uuid",
				String.class, item);

		String id = JsonPath.read(registrar(extintor, respostas(extintor, "conforme"), null)
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id_inspecao");
		mockMvc.perform(put("/api/v1/checklist/itens/" + item).with(comoPerfil(Perfil.ADMIN))
				.contentType(MediaType.APPLICATION_JSON).content("{\"descricao\": \"Texto novo " + UUID.randomUUID()
						+ "\"}"))
				.andExpect(status().isOk());

		assertThat(jdbc.queryForObject("select descricao_item from inspecao_item where inspecao_id = ?::uuid"
				+ " and item_checklist_id = ?::uuid", String.class, id, item)).isEqualTo(original);
	}

	@Test
	void itemSemRespostaRetornaChecklistIncompletoENadaGrava() throws Exception {
		String extintor = criarExtintor(HOJE.minusYears(1), HOJE.minusDays(30));
		List<Map<String, String>> respostas = respostas(extintor, "conforme");
		respostas.remove(respostas.size() - 1);

		registrar(extintor, respostas, null)
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.codigo").value("CHECKLIST_INCOMPLETO"))
				.andExpect(jsonPath("$.detalhes[0].campo").value("itens"));

		assertThat(inspecoesDo(extintor)).isZero();
		consultarExtintor(extintor)
				.andExpect(jsonPath("$.data_ultima_inspecao").value(HOJE.minusDays(30).toString()));
	}

	@Test
	void itemDesconhecidoOuRepetidoRetornaDadosInvalidos() throws Exception {
		String extintor = criarExtintor(HOJE.minusYears(1), HOJE);
		List<Map<String, String>> desconhecido = respostas(extintor, "conforme");
		desconhecido.add(new java.util.HashMap<>(Map.of("item_checklist_id", UUID.randomUUID().toString(),
				"status", "conforme")));
		registrar(extintor, desconhecido, null)
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.codigo").value("DADOS_INVALIDOS"));

		List<Map<String, String>> repetido = respostas(extintor, "conforme");
		repetido.add(repetido.get(0));
		registrar(extintor, repetido, null)
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.codigo").value("DADOS_INVALIDOS"));
		assertThat(inspecoesDo(extintor)).isZero();
	}

	@Test
	void dadosForaDoFormatoRetornam422() throws Exception {
		mockMvc.perform(multipart(URL).file(dados("{não é json")).with(comoUsuario(inspetor, Perfil.INSPETOR)))
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.codigo").value("DADOS_INVALIDOS"))
				.andExpect(jsonPath("$.detalhes[0].campo").value("dados"));

		String extintor = criarExtintor(HOJE.minusYears(1), HOJE);
		registrar(extintor, respostas(extintor, "conforme"), null, OffsetDateTime.now(),
				Map.of("recarga_realizada_em", "03-10-2026"))
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.detalhes[0].campo").value("recarga_realizada_em"));
	}

	@Test
	void fotoJpegValidaEhGuardada() throws Exception {
		String extintor = criarExtintor(HOJE.minusYears(1), HOJE);
		byte[] jpeg = Imagens.jpeg(Color.ORANGE);

		String id = JsonPath.read(registrar(extintor, respostas(extintor, "conforme"), jpeg)
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id_inspecao");

		Map<String, Object> linha = jdbc.queryForMap(
				"select foto_anexo, foto_mime from inspecao where id_inspecao = ?::uuid", id);
		assertThat((byte[]) linha.get("foto_anexo")).isEqualTo(jpeg);
		assertThat(linha.get("foto_mime")).isEqualTo("image/jpeg");
	}

	@Test
	void fotoNaoJpegOuMaiorQueUmMegaRetornaFotoInvalida() throws Exception {
		String extintor = criarExtintor(HOJE.minusYears(1), HOJE);

		registrar(extintor, respostas(extintor, "conforme"), Imagens.png(Color.ORANGE))
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.codigo").value("FOTO_INVALIDA"));
		registrar(extintor, respostas(extintor, "conforme"),
				Arrays.copyOf(Imagens.jpeg(Color.ORANGE), 1024 * 1024 + 1))
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.codigo").value("FOTO_INVALIDA"));
		assertThat(inspecoesDo(extintor)).isZero();
	}

	@Test
	void extintorDesativadoOuInexistenteRetorna404ENadaGrava() throws Exception {
		String extintor = criarExtintor(HOJE.minusYears(1), HOJE);
		List<Map<String, String>> respostas = respostas(extintor, "conforme");
		mockMvc.perform(post("/api/v1/extintores/" + extintor + "/desativar").with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isOk());

		registrar(extintor, respostas, null)
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.codigo").value("EXTINTOR_NAO_ENCONTRADO"));
		registrar(UUID.randomUUID().toString(), respostas, null).andExpect(status().isNotFound());
		assertThat(inspecoesDo(extintor)).isZero();
	}

	@Test
	void inspecaoNaoPodeSerAlteradaNemExcluida() throws Exception {
		String extintor = criarExtintor(HOJE.minusYears(1), HOJE);
		String id = JsonPath.read(registrar(extintor, respostas(extintor, "conforme"), null)
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id_inspecao");

		for (var requisicao : List.of(put(URL + "/" + id), patch(URL + "/" + id), delete(URL + "/" + id))) {
			mockMvc.perform(requisicao.with(comoUsuario(inspetor, Perfil.INSPETOR))
					.contentType(MediaType.APPLICATION_JSON).content("{}"))
					.andExpect(status().is(in(List.of(404, 405))));
		}
		assertThat(inspecoesDo(extintor)).isOne();
	}

	@ParameterizedTest
	@ValueSource(strings = { "ADMIN", "GESTOR" })
	void soInspetorRegistra(Perfil perfil) throws Exception {
		mockMvc.perform(multipart(URL).file(dados("{}")).with(comoPerfil(perfil)))
				.andExpect(status().isForbidden());
	}

	@Test
	void semSessaoRetorna401() throws Exception {
		mockMvc.perform(multipart(URL).file(dados("{}"))).andExpect(status().isUnauthorized());
	}

	private ResultActions registrar(String extintor, List<Map<String, String>> itens, byte[] foto)
			throws Exception {
		return registrar(extintor, itens, foto, OffsetDateTime.now(), Map.of());
	}

	private ResultActions registrar(String extintor, List<Map<String, String>> itens, byte[] foto,
			OffsetDateTime dataInspecao, Map<String, String> extras) throws Exception {
		String itensJson = itens.stream().map(InspecoesControllerTests::json).collect(Collectors.joining(","));
		String extrasJson = extras.entrySet().stream()
				.map(e -> ", \"%s\": \"%s\"".formatted(e.getKey(), e.getValue())).collect(Collectors.joining());
		String corpo = """
				{"extintor_id": "%s", "data_inspecao": "%s", "observacao_geral": "Tudo certo", "itens": [%s]%s}
				""".formatted(extintor, dataInspecao, itensJson, extrasJson);
		var requisicao = multipart(URL).file(dados(corpo));
		if (foto != null) {
			requisicao.file(new MockMultipartFile("foto", "foto.jpg", "image/jpeg", foto));
		}
		return mockMvc.perform(requisicao.with(comoUsuario(inspetor, Perfil.INSPETOR)));
	}

	private static MockMultipartFile dados(String json) {
		return new MockMultipartFile("dados", "", MediaType.APPLICATION_JSON_VALUE, json.getBytes());
	}

	private static String json(Map<String, String> campos) {
		return campos.entrySet().stream().map(e -> "\"%s\": \"%s\"".formatted(e.getKey(), e.getValue()))
				.collect(Collectors.joining(", ", "{", "}"));
	}

	/** Uma resposta para cada item ativo do checklist (o formulário que o app recebe). */
	private List<Map<String, String>> respostas(String extintor, String status) throws Exception {
		String contexto = mockMvc.perform(get("/api/v1/inspecao/extintor/" + extintor)
				.with(comoUsuario(inspetor, Perfil.INSPETOR))).andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		List<String> ids = JsonPath.read(contexto, "$.checklist[*].id_item_checklist");
		List<Map<String, String>> respostas = new ArrayList<>();
		ids.forEach(id -> respostas.add(new java.util.HashMap<>(Map.of("item_checklist_id", id, "status", status))));
		return respostas;
	}

	private ResultActions consultarExtintor(String id) throws Exception {
		return mockMvc.perform(get("/api/v1/extintores/" + id).with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isOk());
	}

	private Integer inspecoesDo(String extintor) {
		return jdbc.queryForObject("select count(*) from inspecao where extintor_id = ?::uuid", Integer.class,
				extintor);
	}

	private String criarExtintor(LocalDate fabricacao, LocalDate ultimaInspecao) throws Exception {
		String corpo = """
				{"cod_extintor": "IR-%s", "tipo_agente": "agua", "capacidade": "10 L", "data_fabricacao": "%s",
				 "data_ultima_inspecao": "%s", "localizacao": "Bloco F"}
				""".formatted(UUID.randomUUID().toString().substring(0, 8), fabricacao, ultimaInspecao);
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
