package com.demo.sipe.extintores.adapter.out.csv;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.demo.sipe.extintores.application.port.out.LeitorPlanilhaPort.ArquivoIlegivelException;
import com.demo.sipe.extintores.application.port.out.LeitorPlanilhaPort.Planilha;

class CsvLeitorPlanilhaAdapterTests {

	private final CsvLeitorPlanilhaAdapter leitor = new CsvLeitorPlanilhaAdapter();

	@Test
	void ignoraBomELinhasVaziasMantendoANumeracaoDoArquivo() {
		String csv = "﻿a;b\r\n1;2\r\n\r\n   \r\n3;4\r\n";

		Planilha planilha = leitor.ler(csv.getBytes(StandardCharsets.UTF_8));

		assertThat(planilha.cabecalho()).containsExactly("a", "b");
		assertThat(planilha.linhas()).extracting("numero").containsExactly(2, 5);
		assertThat(planilha.linhas().get(1).valores()).containsExactly("3", "4");
	}

	@Test
	void camposEntreAspasPodemTerSeparadorEAspas() {
		assertThat(CsvLeitorPlanilhaAdapter.campos("EXT-1;\"Bloco A; sala \"\"B\"\"\";;fim"))
				.isEqualTo(List.of("EXT-1", "Bloco A; sala \"B\"", "", "fim"));
	}

	@Test
	void arquivoQueNaoEUtf8ERecusado() {
		byte[] latin1 = "cod;localização".getBytes(StandardCharsets.ISO_8859_1);

		assertThatThrownBy(() -> leitor.ler(latin1)).isInstanceOf(ArquivoIlegivelException.class)
				.hasMessageContaining("UTF-8");
	}

	@Test
	void arquivoVazioERecusado() {
		assertThatThrownBy(() -> leitor.ler(new byte[0])).isInstanceOf(ArquivoIlegivelException.class);
	}
}
