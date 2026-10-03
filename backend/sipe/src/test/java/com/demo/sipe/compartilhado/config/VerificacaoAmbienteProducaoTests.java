package com.demo.sipe.compartilhado.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.diagnostics.FailureAnalysis;
import org.springframework.mock.env.MockEnvironment;

class VerificacaoAmbienteProducaoTests {

	private final VerificacaoAmbienteProducao verificacao = new VerificacaoAmbienteProducao();

	private static MockEnvironment ambiente(String perfil) {
		MockEnvironment ambiente = new MockEnvironment();
		ambiente.setActiveProfiles(perfil);
		return ambiente;
	}

	@Test
	void comTudoDefinidoSobe() {
		MockEnvironment ambiente = ambiente("prod");
		VerificacaoAmbienteProducao.OBRIGATORIAS.forEach(nome -> ambiente.setProperty(nome, "valor"));

		assertThatCode(() -> verificacao.postProcessEnvironment(ambiente, new SpringApplication()))
				.doesNotThrowAnyException();
	}

	@Test
	void emProducaoListaAsAusentesOuEmBranco() {
		MockEnvironment ambiente = ambiente("prod");
		VerificacaoAmbienteProducao.OBRIGATORIAS.stream().filter(n -> !n.equals("JWT_SECRET"))
				.forEach(nome -> ambiente.setProperty(nome, "valor"));
		ambiente.setProperty("SMTP_HOST", " ");

		var erro = catchThrowableOfType(AmbienteIncompletoException.class,
				() -> verificacao.postProcessEnvironment(ambiente, new SpringApplication()));

		assertThat(erro.getAusentes()).containsExactly("JWT_SECRET", "SMTP_HOST");
		FailureAnalysis analise = new AmbienteIncompletoFailureAnalyzer().analyze(erro);
		assertThat(analise.getDescription()).contains("- JWT_SECRET", "- SMTP_HOST");
		assertThat(analise.getAction()).contains(".env.example", "docs/implantacao-on-prem.md");
	}

	@Test
	void foraDeProducaoNaoExige() {
		assertThatCode(() -> verificacao.postProcessEnvironment(ambiente("dev"), new SpringApplication()))
				.doesNotThrowAnyException();
	}
}
