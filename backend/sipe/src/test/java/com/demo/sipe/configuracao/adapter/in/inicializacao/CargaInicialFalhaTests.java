package com.demo.sipe.configuracao.adapter.in.inicializacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.diagnostics.FailureAnalysis;

import com.demo.sipe.SipeApplication;
import com.demo.sipe.TestcontainersConfiguration;
import com.demo.sipe.configuracao.application.exception.CargaInicialException;

/**
 * Sobe a aplicação num banco vazio sem as variáveis da carga inicial: a subida deve falhar.
 */
class CargaInicialFalhaTests {

	@Test
	void subidaSemVariaveisFalhaListandoAsAusentes() {
		assertThatThrownBy(() -> new SpringApplicationBuilder(SipeApplication.class, TestcontainersConfiguration.class)
				.run("--server.port=0", "--SIPE_FREQUENCIA_INSPECAO_DIAS=0",
						"--JWT_SECRET=segredo-de-teste-com-pelo-menos-32-bytes!"))
				.isInstanceOf(CargaInicialException.class)
				.hasMessageContaining("SIPE_ADMIN_NOME não definida")
				.hasMessageContaining("SIPE_ADMIN_EMAIL não definida")
				.hasMessageContaining("SIPE_ADMIN_SENHA não definida")
				.hasMessageContaining("SIPE_FREQUENCIA_INSPECAO_DIAS deve ser maior ou igual a 1")
				.hasMessageContaining("SIPE_DIAS_ANTECEDENCIA_ALERTA não definida");
	}

	@Test
	void relatorioDeFalhaExplicaVariaveisEAcao() {
		CargaInicialException causa = new CargaInicialException(List.of("SIPE_ADMIN_EMAIL não definida"));

		FailureAnalysis analise = new CargaInicialFailureAnalyzer()
				.analyze(new IllegalStateException("Falha ao executar ApplicationRunner", causa));

		assertThat(analise.getDescription()).contains("SIPE_ADMIN_EMAIL não definida");
		assertThat(analise.getAction()).contains("SIPE_ADMIN_SENHA", "SIPE_FREQUENCIA_INSPECAO_DIAS");
	}
}
