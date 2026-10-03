package com.demo.sipe.compartilhado.domain.acesso;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PerfilTests {

	@ParameterizedTest(name = "{0} gerencia {1}? {2}")
	@CsvSource({
			"ADMIN, ADMIN, false", "ADMIN, GESTOR, true", "ADMIN, INSPETOR, false",
			"GESTOR, ADMIN, false", "GESTOR, GESTOR, false", "GESTOR, INSPETOR, true",
			"INSPETOR, ADMIN, false", "INSPETOR, GESTOR, false", "INSPETOR, INSPETOR, false" })
	void hierarquiaAdminGestorInspetor(Perfil solicitante, Perfil alvo, boolean esperado) {
		assertThat(solicitante.gerencia(alvo)).isEqualTo(esperado);
	}
}
