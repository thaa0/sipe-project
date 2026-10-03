package com.demo.sipe.usuarios.adapter.in.web;

import static com.demo.sipe.SegurancaTeste.comoPerfil;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.demo.sipe.TesteIntegracao;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;

@TesteIntegracao
class InspetoresControllerTests {

	private static final String URL = "/api/v1/inspetores";

	@Autowired
	private MockMvc mockMvc;

	@Test
	void gestorCadastraInspetorAtivoQueApareceNaLista() throws Exception {
		String email = emailUnico();

		cadastrar(Perfil.GESTOR, "Inspetor Novo", email)
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.nome").value("Inspetor Novo"))
				.andExpect(jsonPath("$.email").value(email))
				.andExpect(jsonPath("$.perfil").value("inspetor"))
				.andExpect(jsonPath("$.ativo").value(true))
				.andExpect(jsonPath("$.criado_em").isString())
				.andExpect(jsonPath("$.senha_hash").doesNotExist());

		mockMvc.perform(get(URL).with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@.email == '" + email + "')].nome").value("Inspetor Novo"))
				.andExpect(jsonPath("$[*].perfil", Matchers.everyItem(Matchers.is("inspetor"))));
	}

	@Test
	void emailDuplicadoRetorna409() throws Exception {
		String email = emailUnico();
		cadastrar(Perfil.GESTOR, "Primeiro", email).andExpect(status().isCreated());

		cadastrar(Perfil.GESTOR, "Segundo", email.toUpperCase())
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.codigo").value("EMAIL_JA_CADASTRADO"));
	}

	@Test
	void dadosInvalidosRetornam422() throws Exception {
		mockMvc.perform(post(URL).with(comoPerfil(Perfil.GESTOR)).contentType(MediaType.APPLICATION_JSON)
						.content("{\"nome\": \"Sem email\"}"))
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.codigo").value("DADOS_INVALIDOS"))
				.andExpect(jsonPath("$.detalhes[*].campo", Matchers.containsInAnyOrder("email", "senha")));
	}

	@ParameterizedTest
	@ValueSource(strings = { "ADMIN", "INSPETOR" })
	void adminEInspetorNaoCadastramNemListamInspetores(Perfil perfil) throws Exception {
		cadastrar(perfil, "Inspetor", emailUnico())
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.codigo").value("ACESSO_NEGADO"));
		mockMvc.perform(get(URL).with(comoPerfil(perfil))).andExpect(status().isForbidden());
	}

	private ResultActions cadastrar(Perfil solicitante, String nome, String email) throws Exception {
		return mockMvc.perform(post(URL).with(comoPerfil(solicitante)).contentType(MediaType.APPLICATION_JSON)
				.content("{\"nome\": \"" + nome + "\", \"email\": \"" + email + "\", \"senha\": \"senha-forte-1\"}"));
	}

	private static String emailUnico() {
		return "inspetor-" + UUID.randomUUID().toString().substring(0, 8) + "@ifba.edu.br";
	}
}
