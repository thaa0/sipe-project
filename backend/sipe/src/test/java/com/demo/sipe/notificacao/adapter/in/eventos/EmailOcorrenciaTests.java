package com.demo.sipe.notificacao.adapter.in.eventos;

import static com.demo.sipe.SegurancaTeste.comoPerfil;
import static com.demo.sipe.SegurancaTeste.comoUsuario;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.awt.Color;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.test.web.servlet.MockMvc;

import com.demo.sipe.Imagens;
import com.demo.sipe.TesteIntegracao;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.icegreen.greenmail.junit5.GreenMailExtension;
import com.icegreen.greenmail.util.ServerSetupTest;
import com.jayway.jsonpath.JsonPath;

import jakarta.mail.Address;
import jakarta.mail.Multipart;
import jakarta.mail.Part;
import jakarta.mail.internet.MimeMessage;

/**
 * SIPE-27: e-mail imediato a todos os Gestores ativos ao registrar ocorrência, com servidor SMTP de teste.
 */
@TesteIntegracao
class EmailOcorrenciaTests {

	@RegisterExtension
	static final GreenMailExtension SMTP = new GreenMailExtension(ServerSetupTest.SMTP);

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private JdbcTemplate jdbc;

	/** Executor do @Async (padrão do Spring Boot), para esperar os envios terminarem. */
	@Autowired
	private ThreadPoolTaskExecutor applicationTaskExecutor;

	private String emailAutor;
	private UUID autor;
	private String outroGestor;
	private String gestorInativo;
	private UUID inspetor;
	private String emailInspetor;
	private String codExtintor;
	private String extintor;

	@BeforeEach
	void preparar() throws Exception {
		emailAutor = email("autor");
		autor = criarUsuario("/api/v1/gestores", Perfil.ADMIN, "Gil Gestor", emailAutor);
		outroGestor = email("outro");
		criarUsuario("/api/v1/gestores", Perfil.ADMIN, "Gabi Gestora", outroGestor);
		gestorInativo = email("inativo");
		UUID inativo = criarUsuario("/api/v1/gestores", Perfil.ADMIN, "Gestor Inativo", gestorInativo);
		mockMvc.perform(patch("/api/v1/gestores/" + inativo + "/ativo").with(comoPerfil(Perfil.ADMIN))
				.contentType(MediaType.APPLICATION_JSON).content("{\"ativo\": false}")).andExpect(status().isOk());
		emailInspetor = email("inspetor");
		inspetor = criarUsuario("/api/v1/inspetores", Perfil.GESTOR, "Ivo Inspetor", emailInspetor);
		codExtintor = "EM-" + UUID.randomUUID().toString().substring(0, 8);
		extintor = criarExtintor(codExtintor);
	}

	/** Envio é assíncrono: sem esperar, o e-mail de um teste poderia chegar ao servidor do teste seguinte. */
	@AfterEach
	void esperarAvisosPendentes() throws InterruptedException {
		for (int i = 0; i < 100 && (applicationTaskExecutor.getActiveCount() > 0
				|| !applicationTaskExecutor.getThreadPoolExecutor().getQueue().isEmpty()); i++) {
			Thread.sleep(100);
		}
	}

	@Test
	void todosOsGestoresAtivosRecebemInclusiveOAutor() throws Exception {
		registrar(autor, Perfil.GESTOR, "uso_emergencial", null);

		MimeMessage mensagem = esperarUmaMensagem();
		List<String> destinatarios = Arrays.stream(mensagem.getAllRecipients()).map(Address::toString).toList();
		assertThat(destinatarios).contains(emailAutor, outroGestor).doesNotContain(gestorInativo, emailInspetor);
		assertThat(mensagem.getSubject()).isEqualTo("[SIPE] Ocorrência: Uso emergencial (" + codExtintor + ")");
		String corpo = texto(mensagem);
		assertThat(corpo).contains("Extintor: " + codExtintor, "Localização: Bloco E-mail",
				"Aberta por: Gil Gestor (" + emailAutor + ")", "ficou pendente de recarga.", "Ocorrência de teste");
	}

	@Test
	void fotoVaiAnexa() throws Exception {
		byte[] foto = Imagens.jpeg(Color.CYAN);

		registrar(inspetor, Perfil.INSPETOR, "dano", foto);

		MimeMessage mensagem = esperarUmaMensagem();
		Multipart partes = (Multipart) mensagem.getContent();
		Part anexo = null;
		for (int i = 0; i < partes.getCount(); i++) {
			if (Part.ATTACHMENT.equalsIgnoreCase(partes.getBodyPart(i).getDisposition())) {
				anexo = partes.getBodyPart(i);
			}
		}
		assertThat(anexo).isNotNull();
		assertThat(anexo.getFileName()).isEqualTo("foto-ocorrencia.jpg");
		assertThat(anexo.getContentType()).startsWith("image/jpeg");
		assertThat(anexo.getInputStream().readAllBytes()).isEqualTo(foto);
		assertThat(texto(mensagem)).contains("Aberta por: Ivo Inspetor (" + emailInspetor + ")");
	}

	@Test
	void falhaDoSmtpNaoDesfazAOcorrencia() throws Exception {
		SMTP.stop();

		String id = registrar(inspetor, Perfil.INSPETOR, "outro", null);
		esperarAvisosPendentes();

		assertThat(jdbc.queryForObject("select count(*) from ocorrencia where id_ocorrencia = ?::uuid",
				Integer.class, id)).isOne();
	}

	/** A mensagem deste teste (pelo código do extintor no assunto), enviada uma única vez a todos. */
	private MimeMessage esperarUmaMensagem() throws Exception {
		List<MimeMessage> doTeste = List.of();
		for (int i = 0; i < 100 && doTeste.isEmpty(); i++) {
			SMTP.waitForIncomingEmail(100, 1);
			doTeste = Arrays.stream(SMTP.getReceivedMessages()).filter(m -> assunto(m).contains(codExtintor)).toList();
		}
		assertThat(doTeste).as("e-mail do extintor " + codExtintor).isNotEmpty();
		// O GreenMail guarda uma cópia por destinatário; todas são a mesma mensagem.
		assertThat(doTeste.stream().map(EmailOcorrenciaTests::idMensagem).distinct()).hasSize(1);
		return doTeste.get(0);
	}

	/** Corpo em texto já decodificado (a mensagem vem em quoted-printable, UTF-8). */
	private static String texto(MimeMessage mensagem) throws Exception {
		if (mensagem.getContent() instanceof Multipart partes) {
			for (int i = 0; i < partes.getCount(); i++) {
				if (partes.getBodyPart(i).isMimeType("text/plain")) {
					return (String) partes.getBodyPart(i).getContent();
				}
				if (partes.getBodyPart(i).getContent() instanceof Multipart interna) {
					return (String) interna.getBodyPart(0).getContent();
				}
			}
			throw new IllegalStateException("Sem parte de texto");
		}
		return (String) mensagem.getContent();
	}

	private static String assunto(MimeMessage mensagem) {
		try {
			return mensagem.getSubject();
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

	private String registrar(UUID usuario, Perfil perfil, String tipo, byte[] foto) throws Exception {
		String dados = """
				{"extintor_id": "%s", "tipo": "%s", "descricao": "Ocorrência de teste"}
				""".formatted(extintor, tipo);
		var requisicao = multipart("/api/v1/ocorrencias")
				.file(new MockMultipartFile("dados", "", MediaType.APPLICATION_JSON_VALUE, dados.getBytes()));
		if (foto != null) {
			requisicao.file(new MockMultipartFile("foto", "foto.jpg", "image/jpeg", foto));
		}
		return JsonPath.read(mockMvc.perform(requisicao.with(comoUsuario(usuario, perfil)))
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id_ocorrencia");
	}

	private static String email(String prefixo) {
		return prefixo + "-" + UUID.randomUUID().toString().substring(0, 8) + "@ifba.edu.br";
	}

	private UUID criarUsuario(String url, Perfil solicitante, String nome, String email) throws Exception {
		String corpo = """
				{"nome": "%s", "email": "%s", "senha": "senha-forte-1"}
				""".formatted(nome, email);
		return UUID.fromString(JsonPath.read(mockMvc.perform(post(url).with(comoPerfil(solicitante))
						.contentType(MediaType.APPLICATION_JSON).content(corpo))
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id_usuario"));
	}

	private String criarExtintor(String cod) throws Exception {
		String corpo = """
				{"cod_extintor": "%s", "tipo_agente": "agua", "capacidade": "10 L", "data_fabricacao": "%s",
				 "data_ultima_inspecao": "%s", "localizacao": "Bloco E-mail"}
				""".formatted(cod, LocalDate.now().minusMonths(6), LocalDate.now());
		return JsonPath.read(mockMvc.perform(post("/api/v1/extintores").with(comoPerfil(Perfil.GESTOR))
						.contentType(MediaType.APPLICATION_JSON).content(corpo))
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id_extintor");
	}
}
