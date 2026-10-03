package com.demo.sipe.vencimentos.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.demo.sipe.vencimentos.application.exception.FalhaAvisoException;
import com.demo.sipe.vencimentos.application.port.in.ExecutarAlertasVencimentoUseCase.Resultado;
import com.demo.sipe.vencimentos.application.port.out.AlertaVencimentoRepositoryPort;
import com.demo.sipe.vencimentos.application.port.out.AvisoAlertasPort;
import com.demo.sipe.vencimentos.application.port.out.ExtintoresVencimentoPort;
import com.demo.sipe.vencimentos.domain.model.ChaveAlerta;
import com.demo.sipe.vencimentos.domain.model.ExtintorMonitorado;
import com.demo.sipe.vencimentos.domain.model.TipoVencimento;

class ExecutarAlertasVencimentoServiceTests {

	private static final ZoneId FUSO = ZoneId.of("America/Bahia");
	/** 03/10/2026 às 07:00 no campus. */
	private static final Clock RELOGIO = Clock.fixed(Instant.parse("2026-10-03T10:00:00Z"), FUSO);
	private static final LocalDate HOJE = LocalDate.of(2026, 10, 3);

	private final Set<ChaveAlerta> registrados = new HashSet<>();
	private final List<Integer> avisos = new ArrayList<>();

	private final AlertaVencimentoRepositoryPort repositorio = new AlertaVencimentoRepositoryPort() {
		@Override
		public Set<ChaveAlerta> chavesRegistradas() {
			return Set.copyOf(registrados);
		}

		@Override
		public void registrar(Collection<ChaveAlerta> alertas, OffsetDateTime enviadoEm) {
			registrados.addAll(alertas);
		}
	};

	private ExecutarAlertasVencimentoService servico(List<ExtintorMonitorado> ativos, AvisoAlertasPort aviso) {
		ExtintoresVencimentoPort extintores = new ExtintoresVencimentoPort() {
			@Override
			public int recalcularSituacoes() {
				return 0;
			}

			@Override
			public List<ExtintorMonitorado> ativos() {
				return ativos;
			}
		};
		return new ExecutarAlertasVencimentoService(extintores, () -> 15, repositorio, aviso, RELOGIO, FUSO);
	}

	private static ExtintorMonitorado vencendoEm(int dias) {
		LocalDate longe = HOJE.plusYears(3);
		return new ExtintorMonitorado(UUID.randomUUID(), "EXT", "Bloco", Map.of(TipoVencimento.RECARGA,
				HOJE.plusDays(dias), TipoVencimento.TESTE_HIDROSTATICO, longe, TipoVencimento.INSPECAO, longe));
	}

	private final AvisoAlertasPort avisoOk = (aVencer, vencidos, hoje) -> {
		assertThat(hoje).isEqualTo(HOJE);
		avisos.add(aVencer.size() + vencidos.size());
		return true;
	};

	@Test
	void enviaUmAvisoERegistraParaNaoRepetirNoDiaSeguinte() {
		var servico = servico(List.of(vencendoEm(10), vencendoEm(-2)), avisoOk);

		Resultado primeira = servico.executar();
		Resultado segunda = servico.executar();

		assertThat(primeira).isEqualTo(new Resultado(0, 1, 1, true));
		assertThat(registrados).hasSize(2);
		assertThat(segunda.emailEnviado()).isFalse();
		assertThat(avisos).containsExactly(2);
	}

	@Test
	void semNadaAAvisarNaoEnvia() {
		assertThat(servico(List.of(vencendoEm(40)), avisoOk).executar().emailEnviado()).isFalse();
		assertThat(avisos).isEmpty();
	}

	@Test
	void falhaNoEnvioNaoRegistraEAProximaExecucaoTentaDeNovo() {
		AvisoAlertasPort quebrado = (aVencer, vencidos, hoje) -> {
			throw new FalhaAvisoException("SMTP fora do ar", null);
		};
		List<ExtintorMonitorado> ativos = List.of(vencendoEm(3));

		assertThat(servico(ativos, quebrado).executar().emailEnviado()).isFalse();
		assertThat(registrados).isEmpty();
		assertThat(servico(ativos, avisoOk).executar().emailEnviado()).isTrue();
		assertThat(registrados).hasSize(1);
	}

	@Test
	void semGestorAtivoNaoRegistra() {
		servico(List.of(vencendoEm(3)), (aVencer, vencidos, hoje) -> false).executar();

		assertThat(registrados).isEmpty();
	}
}
