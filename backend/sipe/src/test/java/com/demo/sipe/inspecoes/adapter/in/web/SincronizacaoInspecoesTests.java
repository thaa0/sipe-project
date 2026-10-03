package com.demo.sipe.inspecoes.adapter.in.web;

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
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.demo.sipe.EmailsTeste;
import com.demo.sipe.Imagens;
import com.demo.sipe.TesteIntegracao;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.icegreen.greenmail.junit5.GreenMailExtension;
import com.icegreen.greenmail.util.ServerSetupTest;
import com.jayway.jsonpath.JsonPath;

import jakarta.mail.Multipart;
import jakarta.mail.Part;
import jakarta.mail.internet.MimeMessage;

/**
 * SIPE-24 (sincronização de inspeções offline) e SIPE-25 (e-mail ao Gestor quando não registrada).
 */
@TesteIntegracao
class SincronizacaoInspecoesTests {

	@RegisterExtension
	static final GreenMailExtension SMTP = new GreenMailExtension(ServerSetupTest.SMTP);

	private static final String URL = "/api/v1/inspecoes/sincronizacao";
	private static final LocalDate HOJE = LocalDate.now(ZoneOffset.ofHours(-3));

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private JdbcTemplate jdbc;

	private UUID inspetor;
	private String emailInspetor;
	private String gestor;
	private String item;
	private String descricaoItem;

	@BeforeEach
	void preparar() throws Exception {
		emailInspetor = "sync-" + UUID.randomUUID().toString().substring(0, 8) + "@ifba.edu.br";
		inspetor = criarUsuario("/api/v1/inspetores", Perfil.GESTOR, "Iara Inspetora", emailInspetor);
		gestor = "gestor-sync-" + UUID.randomUUID().toString().substring(0, 8) + "@ifba.edu.br";
		criarUsuario("/api/v1/gestores", Perfil.ADMIN, "Gestor Sync", gestor);
		descricaoItem = "Lacre sync " + UUID.randomUUID();
		item = JsonPath.read(mockMvc.perform(post("/api/v1/checklist/itens").with(comoPerfil(Perfil.ADMIN))
						.contentType(MediaType.APPLICATION_JSON).content("{\"descricao\": \"" + descricaoItem + "\"}"))
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id_item_checklist");
	}

	@Test
	void pendenciaDoQrViraInspecaoComIdDoServidor() throws Exception {
		String extintor = criarExtintor(codigo(), HOJE.minusDays(20));
		OffsetDateTime dataAparelho = OffsetDateTime.now(ZoneOffset.ofHours(-3)).minusHours(5).withNano(0);

		String id = JsonPath.read(sincronizar(extintor, "qr_id", dataAparelho, "nao_conforme", null)
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.resultado").value("registrada"))
				.andExpect(jsonPath("$.motivo").doesNotExist())
				.andReturn().getResponse().getContentAsString(), "$.id_inspecao");

		mockMvc.perform(get("/api/v1/inspecoes/" + id).with(comoPerfil(Perfil.GESTOR)))
				.andExpect(jsonPath("$.extintor.id_extintor").value(extintor))
				.andExpect(jsonPath("$.status_geral").value("nao_conforme"))
				.andExpect(jsonPath("$.itens[0].descricao_item").value(descricaoItem));
		OffsetDateTime gravada = jdbc.queryForObject("select data_inspecao from inspecao where id_inspecao = ?::uuid",
				OffsetDateTime.class, id);
		assertThat(gravada.toInstant()).as("hora do aparelho").isEqualTo(dataAparelho.toInstant());
		assertThat(jdbc.queryForObject("select criado_em > data_inspecao from inspecao where id_inspecao = ?::uuid",
				Boolean.class, id)).as("criado_em = momento do sync").isTrue();
		extintorTem(extintor, "$.data_ultima_inspecao", dataAparelho.toLocalDate().toString());
	}

	@Test
	void codigoDigitadoLocalizaOExtintor() throws Exception {
		String cod = codigo();
		String extintor = criarExtintor(cod, HOJE.minusDays(20));

		sincronizar("  " + cod + " ", "cod_manual", OffsetDateTime.now(), "conforme", null)
				.andExpect(status().isCreated());

		assertThat(jdbc.queryForObject("select count(*) from inspecao where extintor_id = ?::uuid", Integer.class,
				extintor)).isOne();
	}

	@Test
	void inspecaoMaisAntigaNaoRetrocedeAData() throws Exception {
		String extintor = criarExtintor(codigo(), HOJE);

		sincronizar(extintor, "qr_id", OffsetDateTime.now().minusDays(1), "conforme", null)
				.andExpect(status().isCreated());

		extintorTem(extintor, "$.data_ultima_inspecao", HOJE.toString());
	}

	@Test
	void codigoInexistenteNaoGravaEAvisaOsGestores() throws Exception {
		String cod = "NAO-EXISTE-" + UUID.randomUUID().toString().substring(0, 6);
		int antes = jdbc.queryForObject("select count(*) from inspecao", Integer.class);

		sincronizar(cod, "cod_manual", OffsetDateTime.now(), "nao_conforme", null)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.resultado").value("nao_registrada"))
				.andExpect(jsonPath("$.motivo").value("inexistente"))
				.andExpect(jsonPath("$.id_inspecao").doesNotExist());

		assertThat(jdbc.queryForObject("select count(*) from inspecao", Integer.class)).isEqualTo(antes);
		MimeMessage mensagem = mensagemCom(cod);
		assertThat(mensagem.getSubject())
				.isEqualTo("[SIPE] Inspeção não registrada: extintor não encontrado ou desativado (" + cod + ")");
		assertThat(Arrays.stream(mensagem.getAllRecipients()).map(Object::toString)).contains(gestor)
				.doesNotContain(emailInspetor);
		assertThat(EmailsTeste.texto(mensagem)).contains("Motivo: extintor inexistente", "Código informado: " + cod + " (digitado)",
				"Inspetor: Iara Inspetora (" + emailInspetor + ")", "Status geral: Não conforme",
				descricaoItem + ": Não conforme — Observação do item");
	}

	@Test
	void extintorDesativadoNaoGravaEOEmailLevaAFoto() throws Exception {
		String extintor = criarExtintor(codigo(), HOJE);
		mockMvc.perform(post("/api/v1/extintores/" + extintor + "/desativar").with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isOk());
		byte[] foto = Imagens.jpeg(Color.PINK);

		sincronizar(extintor, "qr_id", OffsetDateTime.now(), "conforme", foto)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.motivo").value("desativado"));

		assertThat(jdbc.queryForObject("select count(*) from inspecao where extintor_id = ?::uuid", Integer.class,
				extintor)).isZero();
		MimeMessage mensagem = mensagemCom(extintor);
		assertThat(EmailsTeste.texto(mensagem)).contains("Motivo: extintor desativado", "(QR)");
		Multipart partes = (Multipart) mensagem.getContent();
		boolean temFoto = false;
		for (int i = 0; i < partes.getCount(); i++) {
			Part parte = partes.getBodyPart(i);
			temFoto |= Part.ATTACHMENT.equalsIgnoreCase(parte.getDisposition())
					&& Arrays.equals(parte.getInputStream().readAllBytes(), foto);
		}
		assertThat(temFoto).isTrue();
	}

	@Test
	void smtpForaDoArRetorna503ParaOAparelhoManterAPendencia() throws Exception {
		SMTP.stop();

		sincronizar("NAO-EXISTE-" + UUID.randomUUID(), "cod_manual", OffsetDateTime.now(), "conforme", null)
				.andExpect(status().isServiceUnavailable())
				.andExpect(jsonPath("$.codigo").value("ENVIO_EMAIL_FALHOU"));
	}

	@Test
	void itemDesconhecidoRetorna422() throws Exception {
		String extintor = criarExtintor(codigo(), HOJE);
		String dados = """
				{"identificador_extintor": "%s", "origem_identificador": "qr_id", "data_inspecao": "%s",
				 "respostas": [{"item_checklist_id": "%s", "status": "conforme"}]}
				""".formatted(extintor, OffsetDateTime.now(), UUID.randomUUID());

		mockMvc.perform(multipart(URL).file(parte(dados)).with(comoUsuario(inspetor, Perfil.INSPETOR)))
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.codigo").value("ITEM_DESCONHECIDO"));
	}

	@Test
	void dadosEFotoInvalidosRetornam422() throws Exception {
		mockMvc.perform(multipart(URL).file(parte("{\"origem_identificador\": \"nfc\"}"))
				.with(comoUsuario(inspetor, Perfil.INSPETOR)))
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.codigo").value("DADOS_INVALIDOS"));
		String extintor = criarExtintor(codigo(), HOJE);
		sincronizar(extintor, "qr_id", OffsetDateTime.now(), "conforme", Imagens.png(Color.RED))
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.codigo").value("FOTO_INVALIDA"));
	}

	@Test
	void reenvioDuplicaAInspecaoRiscoAceito() throws Exception {
		String extintor = criarExtintor(codigo(), HOJE);
		OffsetDateTime data = OffsetDateTime.now();

		sincronizar(extintor, "qr_id", data, "conforme", null).andExpect(status().isCreated());
		sincronizar(extintor, "qr_id", data, "conforme", null).andExpect(status().isCreated());

		assertThat(jdbc.queryForObject("select count(*) from inspecao where extintor_id = ?::uuid", Integer.class,
				extintor)).isEqualTo(2);
	}

	@Test
	void soOInspetorSincroniza() throws Exception {
		mockMvc.perform(multipart(URL).file(parte("{}")).with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isForbidden());
		mockMvc.perform(multipart(URL).file(parte("{}"))).andExpect(status().isUnauthorized());
	}

	private ResultActions sincronizar(String identificador, String origem, OffsetDateTime data, String status,
			byte[] foto) throws Exception {
		String dados = """
				{"identificador_extintor": "%s", "origem_identificador": "%s", "data_inspecao": "%s",
				 "observacao_geral": null,
				 "respostas": [{"item_checklist_id": "%s", "status": "%s", "observacao": "Observação do item"}]}
				""".formatted(identificador, origem, data, item, status);
		var requisicao = multipart(URL).file(parte(dados));
		if (foto != null) {
			requisicao.file(new MockMultipartFile("foto", "foto.jpg", "image/jpeg", foto));
		}
		return mockMvc.perform(requisicao.with(comoUsuario(inspetor, Perfil.INSPETOR)));
	}

	private void extintorTem(String id, String campo, String valor) throws Exception {
		mockMvc.perform(get("/api/v1/extintores/" + id).with(comoPerfil(Perfil.GESTOR)))
				.andExpect(jsonPath(campo).value(valor));
	}

	private MimeMessage mensagemCom(String trecho) {
		assertThat(SMTP.waitForIncomingEmail(5000, 1)).isTrue();
		List<MimeMessage> mensagens = Arrays.stream(SMTP.getReceivedMessages())
				.filter(m -> assunto(m).contains(trecho)).collect(Collectors.toList());
		assertThat(mensagens).as("e-mail sobre " + trecho).isNotEmpty();
		return mensagens.get(0);
	}

	private static String assunto(MimeMessage mensagem) {
		try {
			return mensagem.getSubject();
		} catch (Exception e) {
			throw new IllegalStateException(e);
		}
	}

	private static MockMultipartFile parte(String json) {
		return new MockMultipartFile("dados", "", MediaType.APPLICATION_JSON_VALUE, json.getBytes());
	}

	private static String codigo() {
		return "SY-" + UUID.randomUUID().toString().substring(0, 8);
	}

	private UUID criarUsuario(String url, Perfil solicitante, String nome, String email) throws Exception {
		String corpo = """
				{"nome": "%s", "email": "%s", "senha": "senha-forte-1"}
				""".formatted(nome, email);
		return UUID.fromString(JsonPath.read(mockMvc.perform(post(url).with(comoPerfil(solicitante))
						.contentType(MediaType.APPLICATION_JSON).content(corpo))
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id_usuario"));
	}

	private String criarExtintor(String cod, LocalDate ultimaInspecao) throws Exception {
		String corpo = """
				{"cod_extintor": "%s", "tipo_agente": "co2", "capacidade": "6 kg", "data_fabricacao": "%s",
				 "data_ultima_recarga": "%s", "data_ultima_inspecao": "%s", "localizacao": "Bloco Sync"}
				""".formatted(cod, HOJE.minusYears(1), HOJE.minusMonths(1), ultimaInspecao);
		return JsonPath.read(mockMvc.perform(post("/api/v1/extintores").with(comoPerfil(Perfil.GESTOR))
						.contentType(MediaType.APPLICATION_JSON).content(corpo))
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id_extintor");
	}
}
