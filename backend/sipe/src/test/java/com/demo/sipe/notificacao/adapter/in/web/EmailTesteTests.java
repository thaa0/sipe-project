package com.demo.sipe.notificacao.adapter.in.web;

import static com.demo.sipe.SegurancaTeste.comoPerfil;
import static com.demo.sipe.SegurancaTeste.comoUsuario;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import com.demo.sipe.EmailsTeste;
import com.demo.sipe.TesteIntegracao;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.icegreen.greenmail.junit5.GreenMailExtension;
import com.icegreen.greenmail.util.ServerSetupTest;

import jakarta.mail.internet.MimeMessage;

/**
 * SIPE-29: "Enviar e-mail de teste" do Admin, para conferir o SMTP da instância.
 */
@TesteIntegracao
class EmailTesteTests {

	@RegisterExtension
	static final GreenMailExtension SMTP = new GreenMailExtension(ServerSetupTest.SMTP);

	private static final String URL = "/api/v1/configuracao/email-teste";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private JdbcTemplate jdbc;

	private UUID admin;
	private String emailAdmin;

	@BeforeEach
	void admin() {
		var linha = jdbc.queryForMap("select id_usuario, email from usuario where perfil = 'admin' limit 1");
		admin = (UUID) linha.get("id_usuario");
		emailAdmin = (String) linha.get("email");
	}

	@Test
	void enviaParaOProprioAdmin() throws Exception {
		mockMvc.perform(post(URL).with(comoUsuario(admin, Perfil.ADMIN)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.enviado_para").value(emailAdmin));

		assertThat(SMTP.waitForIncomingEmail(5000, 1)).isTrue();
		MimeMessage mensagem = SMTP.getReceivedMessages()[0];
		assertThat(mensagem.getSubject()).isEqualTo("[SIPE] E-mail de teste");
		assertThat(mensagem.getAllRecipients()[0].toString()).isEqualTo(emailAdmin);
		assertThat(EmailsTeste.texto(mensagem)).contains("o envio de e-mails da instância está funcionando");
	}

	@Test
	void smtpForaDoArRetorna503ComOMotivo() throws Exception {
		SMTP.stop();

		mockMvc.perform(post(URL).with(comoUsuario(admin, Perfil.ADMIN)))
				.andExpect(status().isServiceUnavailable())
				.andExpect(jsonPath("$.codigo").value("ENVIO_EMAIL_FALHOU"))
				.andExpect(jsonPath("$.mensagem").value(org.hamcrest.Matchers.containsString("SMTP_")));
	}

	@Test
	void soOAdmin() throws Exception {
		mockMvc.perform(post(URL).with(comoPerfil(Perfil.GESTOR))).andExpect(status().isForbidden());
		mockMvc.perform(post(URL)).andExpect(status().isUnauthorized());
	}
}
