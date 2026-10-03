package com.demo.sipe.autenticacao.adapter.in.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;

import com.demo.sipe.TesteIntegracao;
import com.demo.sipe.autenticacao.application.port.out.TokenPort;
import com.demo.sipe.autenticacao.domain.model.UsuarioAutenticavel;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;

/**
 * Matriz perfil × rota com tokens reais (filtro JWT + @RequerPermissao).
 */
@TesteIntegracao
class ControleAcessoTests {

	private static final String BASE = "/api/v1/teste-acesso/";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private TokenPort tokens;

	@ParameterizedTest(name = "{0} em /{1} → {2}")
	@CsvSource({
			"ADMIN,    admin,    200",
			"ADMIN,    gestor,   403",
			"ADMIN,    inspetor, 403",
			"GESTOR,   admin,    403",
			"GESTOR,   gestor,   200",
			"GESTOR,   inspetor, 403",
			"INSPETOR, admin,    403",
			"INSPETOR, gestor,   403",
			"INSPETOR, inspetor, 200",
			"ADMIN,    admin-gestor,    200",
			"GESTOR,   admin-gestor,    200",
			"INSPETOR, admin-gestor,    403",
			"ADMIN,    gestor-inspetor, 403",
			"GESTOR,   gestor-inspetor, 200",
			"INSPETOR, gestor-inspetor, 200" })
	void cadaPerfilSoAcessaAsRotasDaMatriz(Perfil perfil, String rota, int statusEsperado) throws Exception {
		var resultado = mockMvc.perform(get(BASE + rota).header(HttpHeaders.AUTHORIZATION, "Bearer " + token(perfil)))
				.andExpect(status().is(statusEsperado));
		if (statusEsperado == 403) {
			resultado.andExpect(jsonPath("$.codigo").value("ACESSO_NEGADO"))
					.andExpect(jsonPath("$.detalhes").isArray());
		} else {
			resultado.andExpect(jsonPath("$.rota").value(rota));
		}
	}

	@ParameterizedTest
	@ValueSource(strings = { "admin", "gestor", "inspetor", "admin-gestor", "gestor-inspetor" })
	void semTokenQualquerRotaProtegidaRetorna401(String rota) throws Exception {
		mockMvc.perform(get(BASE + rota))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.codigo").value("NAO_AUTENTICADO"));
	}

	private String token(Perfil perfil) {
		return tokens.gerarAccessToken(
				new UsuarioAutenticavel(UUID.randomUUID(), "Teste", "teste@ifba.edu.br", "hash", perfil, true));
	}
}
