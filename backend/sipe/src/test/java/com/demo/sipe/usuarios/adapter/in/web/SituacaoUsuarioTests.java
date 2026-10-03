package com.demo.sipe.usuarios.adapter.in.web;

import static com.demo.sipe.SegurancaTeste.comoPerfil;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.demo.sipe.TesteIntegracao;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.jayway.jsonpath.JsonPath;

/**
 * Ativar e desativar usuários com tokens reais: efeito no login e na renovação de sessão.
 */
@TesteIntegracao
class SituacaoUsuarioTests {

	private static final String SENHA = "senha-forte-1";
	private static final String ADMIN_EMAIL = "admin@teste.ifba.edu.br";
	private static final String ADMIN_SENHA = "senha-teste-123";

	@Autowired
	private MockMvc mockMvc;

	@Test
	void adminDesativaGestorQueNaoEntraNemRenovaEReativaQueVoltaAEntrar() throws Exception {
		String admin = accessToken(ADMIN_EMAIL, ADMIN_SENHA);
		String email = emailUnico("gestor");
		String id = criar("/api/v1/gestores", admin, email);
		String refresh = JsonPath.read(login(email, SENHA).andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString(), "$.refresh_token");

		alterar("/api/v1/gestores/" + id, admin, false)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.ativo").value(false))
				.andExpect(jsonPath("$.id_usuario").value(id));
		login(email, SENHA).andExpect(status().isUnauthorized());
		mockMvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
						.content("{\"refresh_token\": \"" + refresh + "\"}"))
				.andExpect(status().isUnauthorized());

		alterar("/api/v1/gestores/" + id, admin, true).andExpect(jsonPath("$.ativo").value(true));
		login(email, SENHA).andExpect(status().isOk());
	}

	@Test
	void gestorDesativaInspetorQueNaoEntraMaisEOperacaoEIdempotente() throws Exception {
		String gestor = novoGestorLogado();
		String email = emailUnico("inspetor");
		String id = criar("/api/v1/inspetores", gestor, email);

		alterar("/api/v1/inspetores/" + id, gestor, false).andExpect(status().isOk());
		alterar("/api/v1/inspetores/" + id, gestor, false)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.ativo").value(false));
		login(email, SENHA).andExpect(status().isUnauthorized());
	}

	@Test
	void gestorNaoDesativaGestorNemASiMesmo() throws Exception {
		String admin = accessToken(ADMIN_EMAIL, ADMIN_SENHA);
		String emailGestor = emailUnico("gestor");
		String idGestor = criar("/api/v1/gestores", admin, emailGestor);
		String gestor = accessToken(emailGestor, SENHA);
		String idOutroGestor = criar("/api/v1/gestores", admin, emailUnico("gestor"));

		alterar("/api/v1/gestores/" + idOutroGestor, gestor, false)
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.codigo").value("ACESSO_NEGADO"));
		alterar("/api/v1/inspetores/" + idGestor, gestor, false)
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.codigo").value("OPERACAO_NAO_PERMITIDA"));
		alterar("/api/v1/inspetores/" + idOutroGestor, gestor, false)
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.codigo").value("USUARIO_NAO_ENCONTRADO"));
	}

	@Test
	void adminNaoDesativaInspetor() throws Exception {
		String idInspetor = criar("/api/v1/inspetores", novoGestorLogado(), emailUnico("inspetor"));

		alterar("/api/v1/inspetores/" + idInspetor, accessToken(ADMIN_EMAIL, ADMIN_SENHA), false)
				.andExpect(status().isForbidden());
	}

	@Test
	void requisicoesInvalidas() throws Exception {
		mockMvc.perform(patch("/api/v1/gestores/" + UUID.randomUUID() + "/ativo").with(comoPerfil(Perfil.ADMIN))
						.contentType(MediaType.APPLICATION_JSON).content("{}"))
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.detalhes[0].campo").value("ativo"));
		mockMvc.perform(patch("/api/v1/gestores/" + UUID.randomUUID() + "/ativo").with(comoPerfil(Perfil.ADMIN))
						.contentType(MediaType.APPLICATION_JSON).content("{\"ativo\": false}"))
				.andExpect(status().isNotFound());
		mockMvc.perform(patch("/api/v1/gestores/nao-e-uuid/ativo").with(comoPerfil(Perfil.ADMIN))
						.contentType(MediaType.APPLICATION_JSON).content("{\"ativo\": false}"))
				.andExpect(status().isBadRequest());
		mockMvc.perform(patch("/api/v1/gestores/" + UUID.randomUUID() + "/ativo")
						.contentType(MediaType.APPLICATION_JSON).content("{\"ativo\": false}"))
				.andExpect(status().isUnauthorized());
	}

	// Apoio

	private String novoGestorLogado() throws Exception {
		String email = emailUnico("gestor");
		criar("/api/v1/gestores", accessToken(ADMIN_EMAIL, ADMIN_SENHA), email);
		return accessToken(email, SENHA);
	}

	private String criar(String url, String token, String email) throws Exception {
		String corpo = mockMvc.perform(post(url).header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"nome\": \"Usuário\", \"email\": \"" + email + "\", \"senha\": \"" + SENHA + "\"}"))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		return JsonPath.read(corpo, "$.id_usuario");
	}

	private ResultActions alterar(String urlUsuario, String token, boolean ativo) throws Exception {
		return mockMvc.perform(patch(urlUsuario + "/ativo").header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON).content("{\"ativo\": " + ativo + "}"));
	}

	private ResultActions login(String email, String senha) throws Exception {
		return mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\": \"" + email + "\", \"senha\": \"" + senha + "\"}"));
	}

	private String accessToken(String email, String senha) throws Exception {
		return JsonPath.read(login(email, senha).andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString(), "$.access_token");
	}

	private static String emailUnico(String prefixo) {
		return prefixo + "-" + UUID.randomUUID().toString().substring(0, 8) + "@ifba.edu.br";
	}
}
