package com.demo.sipe.vencimentos.adapter.in.agendamento;

import static com.demo.sipe.SegurancaTeste.comoPerfil;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.demo.sipe.TesteIntegracao;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.demo.sipe.vencimentos.application.port.in.ExecutarAlertasVencimentoUseCase;
import com.icegreen.greenmail.junit5.GreenMailExtension;
import com.icegreen.greenmail.util.ServerSetupTest;
import com.jayway.jsonpath.JsonPath;

import jakarta.mail.internet.MimeMessage;

/**
 * SIPE-28 com SMTP de teste. Antecedência = 15 dias e inspeção a cada 90 dias (TesteIntegracao); água recarrega a
 * cada 12 meses e testa a cada 60. A rotina considera todos os extintores do banco de teste, então as verificações
 * olham só os extintores criados em cada teste.
 */
@TesteIntegracao
class AlertasVencimentoTests {

	@RegisterExtension
	static final GreenMailExtension SMTP = new GreenMailExtension(ServerSetupTest.SMTP);

	private static final LocalDate HOJE = LocalDate.now(ZoneId.of("America/Bahia"));

	@Autowired
	private ExecutarAlertasVencimentoUseCase executarAlertas;

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private JdbcTemplate jdbc;

	/** O e-mail só sai se houver Gestor ativo; não depende de outras classes de teste terem criado um. */
	@BeforeEach
	void garantirGestorAtivo() throws Exception {
		String corpo = """
				{"nome": "Gestor Alertas", "email": "alertas-%s@ifba.edu.br", "senha": "senha-forte-1"}
				""".formatted(UUID.randomUUID());
		mockMvc.perform(post("/api/v1/gestores").with(comoPerfil(Perfil.ADMIN))
				.contentType(MediaType.APPLICATION_JSON).content(corpo)).andExpect(status().isCreated());
	}

	@Test
	void recargaVencendoEm10DiasVaiNaSecaoAVencerUmaUnicaVez() throws Exception {
		String cod = codigo();
		String id = criarExtintor(cod, HOJE.minusMonths(12).plusDays(10), HOJE);

		executarAlertas.executar();

		assertThat(corpoQueCita(cod)).contains("A VENCER", cod + " · Bloco Alertas — Recarga vence em");
		assertThat(alertasDo(id)).containsExactly("recarga/antecipado");

		executarAlertas.executar();
		assertThat(mensagensQueCitam(cod)).as("não alerta de novo").hasSize(1);
		assertThat(alertasDo(id)).hasSize(1);
	}

	@Test
	void vencimentoPassadoVaiParaVencidosEAtualizaASituacao() throws Exception {
		String cod = codigo();
		String id = criarExtintor(cod, HOJE.minusMonths(1), HOJE);
		// O tempo passou: a última inspeção agora tem 100 dias (intervalo de 90).
		jdbc.update("update extintor set data_ultima_inspecao = ? where id_extintor = ?::uuid", HOJE.minusDays(100), id);

		var resultado = executarAlertas.executar();

		assertThat(resultado.situacoesAtualizadas()).isPositive();
		assertThat(corpoQueCita(cod)).contains("VENCIDOS", cod + " · Bloco Alertas — Inspeção venceu em");
		situacao(id).andExpect(jsonPath("$.situacao").value("vencido"));
		assertThat(alertasDo(id)).containsExactly("inspecao/vencido");

		jdbc.update("update extintor set data_ultima_inspecao = ? where id_extintor = ?::uuid", HOJE, id);
		executarAlertas.executar();
		situacao(id).andExpect(jsonPath("$.situacao").value("em_dia"));
	}

	@Test
	void pendenteDeRecargaNaoEhSobrescrito() throws Exception {
		String id = criarExtintor(codigo(), HOJE.minusMonths(1), HOJE);
		jdbc.update("update extintor set situacao = 'pendente_recarga', data_ultima_inspecao = ? "
				+ "where id_extintor = ?::uuid", HOJE.minusDays(100), id);

		executarAlertas.executar();

		situacao(id).andExpect(jsonPath("$.situacao").value("pendente_recarga"));
	}

	@Test
	void extintorDesativadoEhIgnorado() throws Exception {
		String cod = codigo();
		String id = criarExtintor(cod, HOJE.minusMonths(12).plusDays(3), HOJE);
		mockMvc.perform(post("/api/v1/extintores/" + id + "/desativar").with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isOk());

		executarAlertas.executar();

		assertThat(mensagensQueCitam(cod)).isEmpty();
		assertThat(alertasDo(id)).isEmpty();
	}

	@Test
	void falhaDoSmtpNaoRegistraEAProximaExecucaoTentaDeNovo() throws Exception {
		String cod = codigo();
		String id = criarExtintor(cod, HOJE.minusMonths(12).plusDays(5), HOJE);
		SMTP.stop();

		var resultado = executarAlertas.executar();

		assertThat(resultado.emailEnviado()).isFalse();
		assertThat(alertasDo(id)).isEmpty();

		SMTP.start();
		assertThat(executarAlertas.executar().emailEnviado()).isTrue();
		assertThat(corpoQueCita(cod)).contains(cod);
		assertThat(alertasDo(id)).containsExactly("recarga/antecipado");
	}

	@Test
	void gatilhoManualSoNoPerfilDevEParaOAdmin() throws Exception {
		mockMvc.perform(post("/api/v1/dev/alertas-vencimento/executar").with(comoPerfil(Perfil.ADMIN)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email_enviado").isBoolean());
		mockMvc.perform(post("/api/v1/dev/alertas-vencimento/executar").with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isForbidden());
	}

	private ResultActions situacao(String id) throws Exception {
		return mockMvc.perform(get("/api/v1/extintores/" + id).with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isOk());
	}

	private List<String> alertasDo(String id) {
		return jdbc.queryForList("select tipo_vencimento || '/' || fase from alerta_vencimento "
				+ "where extintor_id = ?::uuid order by 1", String.class, id);
	}

	private List<MimeMessage> mensagensQueCitam(String cod) {
		// Uma cópia por destinatário: agrupa pelo Message-ID.
		return Arrays.stream(SMTP.getReceivedMessages()).filter(m -> corpo(m).contains(cod))
				.collect(java.util.stream.Collectors.toMap(AlertasVencimentoTests::idMensagem, m -> m, (a, b) -> a))
				.values().stream().toList();
	}

	private String corpoQueCita(String cod) {
		List<MimeMessage> mensagens = mensagensQueCitam(cod);
		assertThat(mensagens).as("e-mail com " + cod).hasSize(1);
		return corpo(mensagens.get(0));
	}

	private static String corpo(MimeMessage mensagem) {
		try {
			return (String) mensagem.getContent();
		} catch (Exception e) {
			throw new IllegalStateException(e);
		}
	}

	private static String idMensagem(MimeMessage mensagem) {
		try {
			return mensagem.getMessageID();
		} catch (Exception e) {
			throw new IllegalStateException(e);
		}
	}

	private static String codigo() {
		return "AL-" + UUID.randomUUID().toString().substring(0, 8);
	}

	/** Água: recarga a cada 12 meses a partir da última recarga; fabricação recente para o teste não vencer. */
	private String criarExtintor(String cod, LocalDate ultimaRecarga, LocalDate ultimaInspecao) throws Exception {
		String corpo = """
				{"cod_extintor": "%s", "tipo_agente": "agua", "capacidade": "10 L", "data_fabricacao": "%s",
				 "data_ultima_recarga": "%s", "data_ultima_inspecao": "%s", "localizacao": "Bloco Alertas"}
				""".formatted(cod, HOJE.minusYears(2), ultimaRecarga, ultimaInspecao);
		return JsonPath.read(mockMvc.perform(post("/api/v1/extintores").with(comoPerfil(Perfil.GESTOR))
						.contentType(MediaType.APPLICATION_JSON).content(corpo))
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id_extintor");
	}
}
