package com.demo.sipe.extintores.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.demo.sipe.configuracao.domain.model.TipoAgente;
import com.demo.sipe.extintores.domain.exception.ExtintorJaPosicionadoException;
import com.demo.sipe.extintores.domain.exception.PosicaoInvalidaException;

class ExtintorPosicaoTests {

	private final Extintor extintor = Extintor.reconstituir(UUID.randomUUID(), "EXT-1", TipoAgente.AGUA, "10 L",
			LocalDate.of(2024, 1, 1), null, null, LocalDate.of(2026, 9, 1), "Bloco A", null, null, SituacaoExtintor.EM_DIA,
			true, OffsetDateTime.now());

	@Test
	void gravaComSeisCasasESubstitui() {
		Extintor posicionado = extintor.posicionado(new BigDecimal("0.123456789"), BigDecimal.ONE);

		assertThat(posicionado.getPosicaoX()).isEqualByComparingTo("0.123457");
		assertThat(posicionado.getPosicaoY()).isEqualByComparingTo("1");
		assertThat(posicionado.posicionado()).isTrue();
		assertThat(posicionado.posicionado(BigDecimal.ZERO, new BigDecimal("0.5")).getPosicaoX()).isEqualByComparingTo("0");
		assertThat(extintor.posicionado()).isFalse();
	}

	@Test
	void foraDeZeroAUmEhRecusado() {
		assertThatThrownBy(() -> extintor.posicionado(new BigDecimal("-0.01"), new BigDecimal("1.2")))
				.isInstanceOf(PosicaoInvalidaException.class)
				.extracting("detalhes").asList().extracting("campo").containsExactly("posicao_x", "posicao_y");
	}

	@Test
	void primeiraPosicaoSoParaQuemAindaNaoTemPonto() {
		Extintor marcado = extintor.posicionadoPelaPrimeiraVez(new BigDecimal("0.25"), new BigDecimal("0.75"));

		assertThat(marcado.posicionado()).isTrue();
		assertThatThrownBy(() -> marcado.posicionadoPelaPrimeiraVez(BigDecimal.ONE, BigDecimal.ONE))
				.isInstanceOf(ExtintorJaPosicionadoException.class);
		assertThatThrownBy(() -> extintor.posicionadoPelaPrimeiraVez(new BigDecimal("1.5"), BigDecimal.ZERO))
				.isInstanceOf(PosicaoInvalidaException.class);
	}
}
