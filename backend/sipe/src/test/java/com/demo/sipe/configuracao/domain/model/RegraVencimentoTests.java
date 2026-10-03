package com.demo.sipe.configuracao.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.configuracao.domain.exception.RegraVencimentoInvalidaException;

class RegraVencimentoTests {

	private final RegraVencimento co2 = RegraVencimento.reconstituir(UUID.randomUUID(), TipoAgente.CO2, 6, 60);

	@Test
	void alteraOsPrazos() {
		co2.alterarPrazos(4, 48);

		assertThat(co2.getPrazoRecargaMeses()).isEqualTo(4);
		assertThat(co2.getPrazoTesteHidrostaticoMeses()).isEqualTo(48);
	}

	@Test
	void prazosMenoresQueUmSaoRecusadosEnadaMuda() {
		assertThatThrownBy(() -> co2.alterarPrazos(0, -1))
				.isInstanceOf(RegraVencimentoInvalidaException.class)
				.extracting("detalhes").asList()
				.extracting("campo")
				.containsExactly("prazo_recarga_meses", "prazo_teste_hidrostatico_meses");
		assertThat(co2.getPrazoRecargaMeses()).isEqualTo(6);
	}

	@Test
	void codigosDosTipos() {
		assertThat(TipoAgente.deCodigo("po_quimico")).contains(TipoAgente.PO_QUIMICO);
		assertThat(TipoAgente.deCodigo("espuma")).isEmpty();
		assertThat(new DetalheErro("a", "b").campo()).isEqualTo("a");
	}
}
