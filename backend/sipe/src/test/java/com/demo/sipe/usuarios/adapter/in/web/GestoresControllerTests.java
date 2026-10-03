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
class GestoresControllerTests {

	private static final String URL = "/api/v1/gestores";

	@Autowired
	private MockMvc mockMvc;

	@Test
	void adminCadastraGestorAtivoQueApareceNaLista() throws Exception {
		String email = emailUnico();

		cadastrar(Perfil.ADMIN, "Gestor Novo", email, "senha-forte-1")
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id_usuario").isString())
				.andExpect(jsonPath("$.nome").value("Gestor Novo"))
				.andExpect(jsonPath("$.email").value(email))
				.andExpect(jsonPath("$.perfil").value("gestor"))
				.andExpect(jsonPath("$.ativo").value(true))
				.andExpect(jsonPath("$.criado_em").isString())
				.andExpect(jsonPath("$.senha").doesNotExist())
				.andExpect(jsonPath("$.senha_hash").doesNotExist());

		mockMvc.perform(get(URL).with(comoPerfil(Perfil.ADMIN)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@.email == '" + email + "')].ativo").value(true))
				.andExpect(jsonPath("$[*].perfil", Matchers.everyItem(Matchers.is("gestor"))))
				.andExpect(jsonPath("$[*].senha_hash").isEmpty());
	}

	@Test
	void emailDuplicadoMesmoComCaixaDiferenteRetorna409() throws Exception {
		String email = emailUnico();
		cadastrar(Perfil.ADMIN, "Primeiro", email, "senha-forte-1").andExpect(status().isCreated());

		cadastrar(Perfil.ADMIN, "Segundo", "  " + email.toUpperCase(), "senha-forte-1")
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.codigo").value("EMAIL_JA_CADASTRADO"));
	}

	@Test
	void emailDoAdminTambemConflita() throws Exception {
		cadastrar(Perfil.ADMIN, "Outro", "admin@teste.ifba.edu.br", "senha-forte-1")
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.codigo").value("EMAIL_JA_CADASTRADO"));
	}

	@Test
	void dadosInvalidosRetornam422ComOsCampos() throws Exception {
		cadastrar(Perfil.ADMIN, "", "email-invalido", "123")
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.codigo").value("DADOS_INVALIDOS"))
				.andExpect(jsonPath("$.detalhes[*].campo",
						Matchers.containsInAnyOrder("nome", "email", "senha")));
	}

	@Test
	void corpoMalformadoRetorna400() throws Exception {
		mockMvc.perform(post(URL).with(comoPerfil(Perfil.ADMIN)).contentType(MediaType.APPLICATION_JSON)
						.content("{nome:"))
				.andExpect(status().isBadRequest());
	}

	@ParameterizedTest
	@ValueSource(strings = { "GESTOR", "INSPETOR" })
	void gestorEInspetorNaoCadastramNemListamGestores(Perfil perfil) throws Exception {
		cadastrar(perfil, "Gestor", emailUnico(), "senha-forte-1")
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.codigo").value("ACESSO_NEGADO"));
		mockMvc.perform(get(URL).with(comoPerfil(perfil))).andExpect(status().isForbidden());
	}

	@Test
	void semTokenRetorna401() throws Exception {
		mockMvc.perform(get(URL)).andExpect(status().isUnauthorized());
	}

	private ResultActions cadastrar(Perfil solicitante, String nome, String email, String senha) throws Exception {
		return mockMvc.perform(post(URL).with(comoPerfil(solicitante)).contentType(MediaType.APPLICATION_JSON)
				.content("{\"nome\": \"" + nome + "\", \"email\": \"" + email + "\", \"senha\": \"" + senha + "\"}"));
	}

	private static String emailUnico() {
		return "gestor-" + UUID.randomUUID().toString().substring(0, 8) + "@ifba.edu.br";
	}
}
