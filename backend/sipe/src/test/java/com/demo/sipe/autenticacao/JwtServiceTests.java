package com.demo.sipe.autenticacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;

import org.junit.jupiter.api.Test;

import com.demo.sipe.usuarios.Perfil;
import com.demo.sipe.usuarios.Usuario;

class JwtServiceTests {

	private static final String SEGREDO = "segredo-de-teste-com-pelo-menos-32-bytes!";
	private static final Instant AGORA = Instant.parse("2026-10-02T12:00:00Z");

	private final Usuario gestor = new Usuario("Gestor", "gestor@ifba.edu.br", "hash", Perfil.GESTOR);
	private final JwtService jwtService = servico(SEGREDO, AGORA);

	@Test
	void accessTokenGeradoEValidoComIdEPerfil() {
		UsuarioAutenticado usuario = jwtService.validarAccessToken(jwtService.gerarAccessToken(gestor));

		assertThat(usuario.idUsuario()).isEqualTo(gestor.getId());
		assertThat(usuario.perfil()).isEqualTo(Perfil.GESTOR);
	}

	@Test
	void refreshTokenGeradoEValidoComId() {
		assertThat(jwtService.validarRefreshToken(jwtService.gerarRefreshToken(gestor))).isEqualTo(gestor.getId());
	}

	@Test
	void accessTokenContemClaimsMinimas() {
		String payload = new String(Base64.getUrlDecoder().decode(jwtService.gerarAccessToken(gestor).split("\\.")[1]));

		assertThat(payload).contains("\"sub\":\"" + gestor.getId() + "\"", "\"perfil\":\"gestor\"", "\"exp\":",
				"\"tipo\":\"access\"");
	}

	@Test
	void tokenExpiradoLancaTokenExpirado() {
		String access = jwtService.gerarAccessToken(gestor);
		String refresh = jwtService.gerarRefreshToken(gestor);
		JwtService depois = servico(SEGREDO, AGORA.plus(Duration.ofDays(8)));

		assertThatThrownBy(() -> depois.validarAccessToken(access)).isInstanceOf(TokenExpiradoException.class);
		assertThatThrownBy(() -> depois.validarRefreshToken(refresh)).isInstanceOf(TokenExpiradoException.class);
	}

	@Test
	void tokenAssinadoComOutroSegredoEInvalido() {
		String token = servico("outro-segredo-tambem-com-mais-de-32-bytes", AGORA).gerarAccessToken(gestor);

		assertThatThrownBy(() -> jwtService.validarAccessToken(token)).isInstanceOf(TokenInvalidoException.class);
	}

	@Test
	void tokenComPayloadAdulteradoEInvalido() {
		String[] partes = jwtService.gerarAccessToken(gestor).split("\\.");
		String payload = new String(Base64.getUrlDecoder().decode(partes[1])).replace("gestor", "admin");
		String adulterado = partes[0] + "." + Base64.getUrlEncoder().withoutPadding().encodeToString(payload.getBytes())
				+ "." + partes[2];

		assertThatThrownBy(() -> jwtService.validarAccessToken(adulterado))
				.isInstanceOf(TokenInvalidoException.class);
	}

	@Test
	void tokenSemAssinaturaAlgNoneEInvalido() {
		String[] partes = jwtService.gerarAccessToken(gestor).split("\\.");
		String cabecalhoNone = Base64.getUrlEncoder().withoutPadding().encodeToString("{\"alg\":\"none\"}".getBytes());

		assertThatThrownBy(() -> jwtService.validarAccessToken(cabecalhoNone + "." + partes[1] + "."))
				.isInstanceOf(TokenInvalidoException.class);
	}

	@Test
	void tipoTrocadoEInvalido() {
		String access = jwtService.gerarAccessToken(gestor);
		String refresh = jwtService.gerarRefreshToken(gestor);

		assertThatThrownBy(() -> jwtService.validarRefreshToken(access)).isInstanceOf(TokenInvalidoException.class);
		assertThatThrownBy(() -> jwtService.validarAccessToken(refresh)).isInstanceOf(TokenInvalidoException.class);
	}

	@Test
	void textoQualquerEInvalido() {
		assertThatThrownBy(() -> jwtService.validarAccessToken("nao-e-um-jwt"))
				.isInstanceOf(TokenInvalidoException.class);
		assertThatThrownBy(() -> jwtService.validarRefreshToken("")).isInstanceOf(TokenInvalidoException.class);
	}

	@Test
	void segredoAusenteOuCurtoImpedeASubida() {
		assertThatThrownBy(() -> servico(null, AGORA)).isInstanceOf(IllegalStateException.class)
				.hasMessageContaining("JWT_SECRET");
		assertThatThrownBy(() -> servico("curto", AGORA)).isInstanceOf(IllegalStateException.class)
				.hasMessageContaining("32 bytes");
	}

	private static JwtService servico(String segredo, Instant agora) {
		return new JwtService(new JwtProperties(segredo, Duration.ofMinutes(15), Duration.ofDays(7)),
				Clock.fixed(agora, ZoneOffset.UTC));
	}
}
