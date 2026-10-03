package com.demo.sipe.usuarios.domain.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;

class RegrasCadastroUsuarioTests {

	private final RegrasCadastroUsuario regras = new RegrasCadastroUsuario(8);

	@Test
	void dadosValidosNaoTemProblemas() {
		assertThat(regras.validar("Maria", " Maria@IFBA.edu.br ", "12345678")).isEmpty();
	}

	@Test
	void devolveTodosOsProblemasDeUmaVez() {
		assertThat(regras.validar(" ", "sem-arroba", "curta"))
				.extracting(DetalheErro::campo)
				.containsExactly("nome", "email", "senha");
	}

	@Test
	void camposNulosSaoInvalidos() {
		assertThat(regras.validar(null, null, null)).hasSize(3);
	}

	@Test
	void limitesDeTamanho() {
		assertThat(regras.validar("a".repeat(151), "a@b.co", "12345678")).extracting(DetalheErro::campo)
				.containsExactly("nome");
		assertThat(regras.validar("Ana", "a@b.co", "x".repeat(73))).extracting(DetalheErro::campo)
				.containsExactly("senha");
	}
}
