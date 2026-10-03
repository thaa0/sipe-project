package com.demo.sipe.extintores.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.demo.sipe.configuracao.domain.model.TipoAgente;
import com.demo.sipe.extintores.application.port.in.ExtintorDetalhado;
import com.demo.sipe.extintores.application.port.out.ExtintorRepositoryPort;
import com.demo.sipe.extintores.application.port.out.ParametrosVencimentoPort;
import com.demo.sipe.extintores.domain.exception.CodExtintorDuplicadoException;
import com.demo.sipe.extintores.domain.model.DadosBrutosExtintor;
import com.demo.sipe.extintores.domain.model.ParametrosVencimento;
import com.demo.sipe.extintores.domain.model.SituacaoExtintor;

class CadastrarExtintorServiceTests {

	private final ExtintorRepositoryPort repositorio = mock(ExtintorRepositoryPort.class);
	private final ParametrosVencimentoPort parametros = mock(ParametrosVencimentoPort.class);
	/** 03/10/2026 às 01:00 UTC = 02/10/2026 às 22:00 na Bahia. */
	private final CadastrarExtintorService servico = new CadastrarExtintorService(repositorio, parametros,
			Clock.fixed(Instant.parse("2026-10-03T01:00:00Z"), ZoneOffset.UTC), ZoneId.of("America/Bahia"));

	CadastrarExtintorServiceTests() {
		when(parametros.vigentes()).thenReturn(new ParametrosVencimento(
				Map.of(TipoAgente.CO2, new ParametrosVencimento.Prazos(6, 60)), 30));
		when(repositorio.salvar(any())).thenAnswer(i -> i.getArgument(0));
	}

	private static DadosBrutosExtintor co2(String recarga) {
		return new DadosBrutosExtintor("EXT-9", "co2", "6 kg", "2024-01-15", recarga, null, "2026-09-10", "Bloco B");
	}

	@Test
	void cadastraEmDiaComVencimentos() {
		ExtintorDetalhado detalhado = servico.cadastrar(co2("2026-04-02"));

		assertThat(detalhado.extintor().getSituacao()).isEqualTo(SituacaoExtintor.EM_DIA);
		assertThat(detalhado.vencimentos().recarga()).isEqualTo(LocalDate.of(2026, 10, 2));
		assertThat(detalhado.vencimentos().inspecao()).isEqualTo(LocalDate.of(2026, 10, 10));
	}

	@Test
	void hojeEhCalculadoNoFusoDoCampus() {
		// Recarga vence em 01/10/2026: no fuso da Bahia ainda é 02/10, então já venceu.
		assertThat(servico.cadastrar(co2("2026-04-01")).extintor().getSituacao()).isEqualTo(SituacaoExtintor.VENCIDO);
	}

	@Test
	void codigoDuplicadoNaoGrava() {
		when(repositorio.existePorCodigo("EXT-9")).thenReturn(true);

		assertThatThrownBy(() -> servico.cadastrar(co2(null))).isInstanceOf(CodExtintorDuplicadoException.class);
		verify(repositorio, never()).salvar(any());
	}
}
