package com.demo.sipe.autenticacao.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.demo.sipe.TesteIntegracao;
import com.demo.sipe.autenticacao.adapter.out.jwt.JwtProperties;
import com.demo.sipe.autenticacao.adapter.out.jwt.JwtTokenAdapter;
import com.demo.sipe.autenticacao.domain.model.UsuarioAutenticavel;
import com.demo.sipe.usuarios.application.port.out.UsuarioRepositoryPort;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.demo.sipe.usuarios.domain.model.Usuario;
import com.jayway.jsonpath.JsonPath;

@TesteIntegracao
class AutenticacaoControllerTests {

	private static final String SENHA = "senha-correta-123";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UsuarioRepositoryPort usuarioRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private JwtProperties jwtProperties;

	// Login

	@Test
	void usuarioAtivoComCredenciaisCorretasRecebeTokensEDados() throws Exception {
		Usuario gestor = criarUsuario(Perfil.GESTOR);

		login(gestor.getEmail(), SENHA)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.access_token").isString())
				.andExpect(jsonPath("$.refresh_token").isString())
				.andExpect(jsonPath("$.usuario.id_usuario").value(gestor.getId().toString()))
				.andExpect(jsonPath("$.usuario.nome").value(gestor.getNome()))
				.andExpect(jsonPath("$.usuario.perfil").value("gestor"));
	}

	@Test
	void emailComMaiusculasEEspacosTambemEntra() throws Exception {
		Usuario inspetor = criarUsuario(Perfil.INSPETOR);

		login("  " + inspetor.getEmail().toUpperCase() + " ", SENHA).andExpect(status().isOk());
	}

	@Test
	void senhaErradaEEmailInexistenteRespondemIgual() throws Exception {
		Usuario gestor = criarUsuario(Perfil.GESTOR);

		String senhaErrada = login(gestor.getEmail(), "senha-errada")
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.codigo").value("CREDENCIAIS_INVALIDAS"))
				.andExpect(jsonPath("$.mensagem").value("Credenciais inválidas."))
				.andReturn().getResponse().getContentAsString();
		String emailInexistente = login("ninguem-" + UUID.randomUUID() + "@ifba.edu.br", SENHA)
				.andExpect(status().isUnauthorized())
				.andReturn().getResponse().getContentAsString();

		assertThat(emailInexistente).isEqualTo(senhaErrada);
	}

	@Test
	void usuarioInativoNaoEntra() throws Exception {
		Usuario inspetor = criarUsuario(Perfil.INSPETOR);
		desativar(inspetor);

		login(inspetor.getEmail(), SENHA)
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.codigo").value("CREDENCIAIS_INVALIDAS"));
	}

	@Test
	void corpoInvalidoRetorna400() throws Exception {
		mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
						.content("{\"email\": \"\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.codigo").value("DADOS_INVALIDOS"));
		mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content("nao-e-json"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.codigo").value("REQUISICAO_INVALIDA"));
	}

	// Refresh

	@Test
	void refreshValidoDevolveNovosTokensQueFuncionam() throws Exception {
		Usuario gestor = criarUsuario(Perfil.GESTOR);
		String refresh = JsonPath.read(corpoLogin(gestor), "$.refresh_token");

		String corpo = refresh(refresh)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.access_token").isString())
				.andExpect(jsonPath("$.refresh_token").isString())
				.andReturn().getResponse().getContentAsString();

		String novoAccess = JsonPath.read(corpo, "$.access_token");
		mockMvc.perform(get("/api/v1/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + novoAccess))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id_usuario").value(gestor.getId().toString()));
		refresh(JsonPath.read(corpo, "$.refresh_token")).andExpect(status().isOk());
	}

	@Test
	void refreshAdulteradoRetornaTokenInvalido() throws Exception {
		Usuario gestor = criarUsuario(Perfil.GESTOR);
		String refresh = JsonPath.read(corpoLogin(gestor), "$.refresh_token");
		String adulterado = refresh.substring(0, refresh.length() - 4) + "AAAA";

		refresh(adulterado)
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.codigo").value("TOKEN_INVALIDO"));
	}

	@Test
	void refreshExpiradoRetornaTokenExpirado() throws Exception {
		Usuario gestor = criarUsuario(Perfil.GESTOR);
		String refreshAntigo = tokensNoPassado().gerarRefreshToken(autenticavel(gestor));

		refresh(refreshAntigo)
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.codigo").value("TOKEN_EXPIRADO"));
	}

	@Test
	void refreshDeUsuarioInativadoRetorna401() throws Exception {
		Usuario inspetor = criarUsuario(Perfil.INSPETOR);
		String refresh = JsonPath.read(corpoLogin(inspetor), "$.refresh_token");
		desativar(inspetor);

		refresh(refresh)
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.codigo").value("TOKEN_INVALIDO"));
	}

	@Test
	void accessTokenNaoServeComoRefresh() throws Exception {
		Usuario gestor = criarUsuario(Perfil.GESTOR);
		String access = JsonPath.read(corpoLogin(gestor), "$.access_token");

		refresh(access)
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.codigo").value("TOKEN_INVALIDO"));
	}

	// Rotas autenticadas

	@Test
	void meDevolveDadosDoUsuarioLogado() throws Exception {
		Usuario inspetor = criarUsuario(Perfil.INSPETOR);
		String access = JsonPath.read(corpoLogin(inspetor), "$.access_token");

		mockMvc.perform(get("/api/v1/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + access))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id_usuario").value(inspetor.getId().toString()))
				.andExpect(jsonPath("$.nome").value(inspetor.getNome()))
				.andExpect(jsonPath("$.email").value(inspetor.getEmail()))
				.andExpect(jsonPath("$.perfil").value("inspetor"))
				.andExpect(jsonPath("$.senha_hash").doesNotExist());
	}

	@Test
	void accessTokenExpiradoRetornaTokenExpirado() throws Exception {
		Usuario gestor = criarUsuario(Perfil.GESTOR);
		String accessAntigo = tokensNoPassado().gerarAccessToken(autenticavel(gestor));

		mockMvc.perform(get("/api/v1/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + accessAntigo))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.codigo").value("TOKEN_EXPIRADO"));
	}

	@Test
	void tokenInvalidoNoCabecalhoRetornaTokenInvalido() throws Exception {
		mockMvc.perform(get("/api/v1/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer abc.def.ghi"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.codigo").value("TOKEN_INVALIDO"));
	}

	@Test
	void semTokenRetornaNaoAutenticado() throws Exception {
		mockMvc.perform(get("/api/v1/auth/me"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.codigo").value("NAO_AUTENTICADO"));
	}

	@Test
	void logoutAutenticadoRetorna204ESemTokenRetorna401() throws Exception {
		Usuario gestor = criarUsuario(Perfil.GESTOR);
		String access = JsonPath.read(corpoLogin(gestor), "$.access_token");

		mockMvc.perform(post("/api/v1/auth/logout").header(HttpHeaders.AUTHORIZATION, "Bearer " + access))
				.andExpect(status().isNoContent());
		mockMvc.perform(post("/api/v1/auth/logout")).andExpect(status().isUnauthorized());
	}

	@Test
	void tokenRealDeAdminAcessaConfiguracaoEDeGestorRecebe403() throws Exception {
		String accessAdmin = JsonPath.read(login("admin@teste.ifba.edu.br", "senha-teste-123")
				.andExpect(status().isOk()).andReturn().getResponse().getContentAsString(), "$.access_token");
		String accessGestor = JsonPath.read(corpoLogin(criarUsuario(Perfil.GESTOR)), "$.access_token");

		mockMvc.perform(get("/api/v1/configuracao").header(HttpHeaders.AUTHORIZATION, "Bearer " + accessAdmin))
				.andExpect(status().isOk());
		mockMvc.perform(patch("/api/v1/configuracao").header(HttpHeaders.AUTHORIZATION, "Bearer " + accessGestor)
						.contentType(MediaType.APPLICATION_JSON).content("{\"frequencia_inspecao_dias\": 30}"))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.codigo").value("ACESSO_NEGADO"));
	}

	// Apoio

	private Usuario criarUsuario(Perfil perfil) {
		String id = UUID.randomUUID().toString().substring(0, 8);
		return usuarioRepository.salvar(Usuario.novo("Usuário " + id, perfil.getCodigo() + "-" + id + "@ifba.edu.br",
				passwordEncoder.encode(SENHA), perfil, OffsetDateTime.now()));
	}

	private void desativar(Usuario usuario) {
		jdbcTemplate.update("update usuario set ativo = false where id_usuario = ?", usuario.getId());
	}

	private static UsuarioAutenticavel autenticavel(Usuario usuario) {
		return new UsuarioAutenticavel(usuario.getId(), usuario.getNome(), usuario.getEmail(), usuario.getSenhaHash(),
				usuario.getPerfil(), usuario.isAtivo());
	}

	private ResultActions login(String email, String senha) throws Exception {
		return mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\": \"" + email + "\", \"senha\": \"" + senha + "\"}"));
	}

	private String corpoLogin(Usuario usuario) throws Exception {
		return login(usuario.getEmail(), SENHA).andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
	}

	private ResultActions refresh(String refreshToken) throws Exception {
		return mockMvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
				.content("{\"refresh_token\": \"" + refreshToken + "\"}"));
	}

	/** Mesmo segredo da aplicação, mas com relógio no passado: os tokens gerados já nascem vencidos. */
	private JwtTokenAdapter tokensNoPassado() {
		Clock passado = Clock.offset(Clock.systemUTC(),
				jwtProperties.refreshValidade().plus(Duration.ofDays(1)).negated());
		return new JwtTokenAdapter(jwtProperties, passado);
	}
}
