package com.demo.sipe.autenticacao.adapter.out.jwt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.demo.sipe.autenticacao.domain.exception.TokenExpiradoException;
import com.demo.sipe.autenticacao.domain.exception.TokenInvalidoException;
import com.demo.sipe.compartilhado.domain.acesso.UsuarioAutenticado;
import com.demo.sipe.autenticacao.domain.model.UsuarioAutenticavel;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;

class JwtTokenAdapterTests {

	private static final String SEGREDO = "segredo-de-teste-com-pelo-menos-32-bytes!";
	private static final Instant AGORA = Instant.parse("2026-10-02T12:00:00Z");

	private final UsuarioAutenticavel gestor = new UsuarioAutenticavel(UUID.randomUUID(), "Gestor",
			"gestor@ifba.edu.br", "hash", Perfil.GESTOR, true);
	private final JwtTokenAdapter tokens = adaptador(SEGREDO, AGORA);

	@Test
	void accessTokenGeradoEValidoComIdEPerfil() {
		UsuarioAutenticado usuario = tokens.validarAccessToken(tokens.gerarAccessToken(gestor));

		assertThat(usuario.idUsuario()).isEqualTo(gestor.idUsuario());
		assertThat(usuario.perfil()).isEqualTo(Perfil.GESTOR);
	}

	@Test
	void refreshTokenGeradoEValidoComId() {
		assertThat(tokens.validarRefreshToken(tokens.gerarRefreshToken(gestor))).isEqualTo(gestor.idUsuario());
	}

	@Test
	void accessTokenContemClaimsMinimas() {
		String payload = new String(Base64.getUrlDecoder().decode(tokens.gerarAccessToken(gestor).split("\\.")[1]));

		assertThat(payload).contains("\"sub\":\"" + gestor.idUsuario() + "\"", "\"perfil\":\"gestor\"", "\"exp\":",
				"\"tipo\":\"access\"");
	}

	@Test
	void tokenExpiradoLancaTokenExpirado() {
		String access = tokens.gerarAccessToken(gestor);
		String refresh = tokens.gerarRefreshToken(gestor);
		JwtTokenAdapter depois = adaptador(SEGREDO, AGORA.plus(Duration.ofDays(8)));

		assertThatThrownBy(() -> depois.validarAccessToken(access)).isInstanceOf(TokenExpiradoException.class);
		assertThatThrownBy(() -> depois.validarRefreshToken(refresh)).isInstanceOf(TokenExpiradoException.class);
	}

	@Test
	void tokenAssinadoComOutroSegredoEInvalido() {
		String token = adaptador("outro-segredo-tambem-com-mais-de-32-bytes", AGORA).gerarAccessToken(gestor);

		assertThatThrownBy(() -> tokens.validarAccessToken(token)).isInstanceOf(TokenInvalidoException.class);
	}

	@Test
	void tokenComPayloadAdulteradoEInvalido() {
		String[] partes = tokens.gerarAccessToken(gestor).split("\\.");
		String payload = new String(Base64.getUrlDecoder().decode(partes[1])).replace("gestor", "admin");
		String adulterado = partes[0] + "." + Base64.getUrlEncoder().withoutPadding().encodeToString(payload.getBytes())
				+ "." + partes[2];

		assertThatThrownBy(() -> tokens.validarAccessToken(adulterado)).isInstanceOf(TokenInvalidoException.class);
	}

	@Test
	void tokenSemAssinaturaAlgNoneEInvalido() {
		String[] partes = tokens.gerarAccessToken(gestor).split("\\.");
		String cabecalhoNone = Base64.getUrlEncoder().withoutPadding().encodeToString("{\"alg\":\"none\"}".getBytes());

		assertThatThrownBy(() -> tokens.validarAccessToken(cabecalhoNone + "." + partes[1] + "."))
				.isInstanceOf(TokenInvalidoException.class);
	}

	@Test
	void tipoTrocadoEInvalido() {
		String access = tokens.gerarAccessToken(gestor);
		String refresh = tokens.gerarRefreshToken(gestor);

		assertThatThrownBy(() -> tokens.validarRefreshToken(access)).isInstanceOf(TokenInvalidoException.class);
		assertThatThrownBy(() -> tokens.validarAccessToken(refresh)).isInstanceOf(TokenInvalidoException.class);
	}

	@Test
	void textoQualquerEInvalido() {
		assertThatThrownBy(() -> tokens.validarAccessToken("nao-e-um-jwt")).isInstanceOf(TokenInvalidoException.class);
		assertThatThrownBy(() -> tokens.validarRefreshToken("")).isInstanceOf(TokenInvalidoException.class);
	}

	@Test
	void segredoAusenteOuCurtoImpedeASubida() {
		assertThatThrownBy(() -> adaptador(null, AGORA)).isInstanceOf(IllegalStateException.class)
				.hasMessageContaining("JWT_SECRET");
		assertThatThrownBy(() -> adaptador("curto", AGORA)).isInstanceOf(IllegalStateException.class)
				.hasMessageContaining("32 bytes");
	}

	private static JwtTokenAdapter adaptador(String segredo, Instant agora) {
		return new JwtTokenAdapter(new JwtProperties(segredo, Duration.ofMinutes(15), Duration.ofDays(7)),
				Clock.fixed(agora, ZoneOffset.UTC));
	}
}
