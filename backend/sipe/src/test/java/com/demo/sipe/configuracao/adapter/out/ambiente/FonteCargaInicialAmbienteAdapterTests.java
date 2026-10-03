package com.demo.sipe.configuracao.adapter.out.ambiente;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import com.demo.sipe.configuracao.application.exception.CargaInicialException;
import com.demo.sipe.configuracao.application.port.out.FonteCargaInicialPort.ValoresCargaInicial;

class FonteCargaInicialAmbienteAdapterTests {

	@Test
	void valoresValidosSaoConvertidos() {
		var fonte = new FonteCargaInicialAmbienteAdapter(
				new CargaInicialProperties("Admin", "admin@ifba.edu.br", "senha", " 30 ", "1"));

		ValoresCargaInicial valores = fonte.ler(true, true);

		assertThat(valores.admin().email()).isEqualTo("admin@ifba.edu.br");
		assertThat(valores.configuracao().frequenciaInspecaoDias()).isEqualTo(30);
		assertThat(valores.configuracao().diasAntecedenciaAlerta()).isEqualTo(1);
	}

	@Test
	void acumulaTodosOsProblemasNumaUnicaFalha() {
		var fonte = new FonteCargaInicialAmbienteAdapter(new CargaInicialProperties(" ", "sem-arroba", null, "abc", "0"));

		assertThatThrownBy(() -> fonte.ler(true, true))
				.isInstanceOf(CargaInicialException.class)
				.extracting("problemas").asList()
				.containsExactly("SIPE_ADMIN_NOME não definida", "SIPE_ADMIN_SENHA não definida",
						"SIPE_ADMIN_EMAIL não é um e-mail válido", "SIPE_FREQUENCIA_INSPECAO_DIAS deve ser um número inteiro",
						"SIPE_DIAS_ANTECEDENCIA_ALERTA deve ser maior ou igual a 1");
	}

	@Test
	void exigeSoOQueFoiPedido() {
		var fonte = new FonteCargaInicialAmbienteAdapter(new CargaInicialProperties(null, null, null, "30", "15"));

		ValoresCargaInicial valores = fonte.ler(false, true);

		assertThat(valores.admin()).isNull();
		assertThat(valores.configuracao().frequenciaInspecaoDias()).isEqualTo(30);
	}
}
