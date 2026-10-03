package com.demo.sipe.vencimentos.domain.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class SelecaoAlertasTests {

	private static final LocalDate HOJE = LocalDate.of(2026, 10, 3);
	private static final int ANTECEDENCIA = 15;
	private static final LocalDate LONGE = HOJE.plusYears(2);

	private static ExtintorMonitorado extintor(LocalDate recarga, LocalDate teste, LocalDate inspecao) {
		return new ExtintorMonitorado(UUID.randomUUID(), "EXT-1", "Bloco A", Map.of(TipoVencimento.RECARGA, recarga,
				TipoVencimento.TESTE_HIDROSTATICO, teste, TipoVencimento.INSPECAO, inspecao));
	}

	private static List<AlertaPendente> selecionar(ExtintorMonitorado extintor, Set<ChaveAlerta> enviados) {
		return SelecaoAlertas.selecionar(List.of(extintor), HOJE, ANTECEDENCIA, enviados);
	}

	@Test
	void recargaVencendoEm10DiasEntraComoAVencer() {
		List<AlertaPendente> alertas = selecionar(extintor(HOJE.plusDays(10), LONGE, LONGE), Set.of());

		assertThat(alertas).singleElement().satisfies(a -> {
			assertThat(a.tipo()).isEqualTo(TipoVencimento.RECARGA);
			assertThat(a.fase()).isEqualTo(FaseAlerta.ANTECIPADO);
			assertThat(a.dataVencimento()).isEqualTo(HOJE.plusDays(10));
		});
	}

	@Test
	void limitesDaAntecedencia() {
		assertThat(selecionar(extintor(HOJE.plusDays(ANTECEDENCIA), LONGE, LONGE), Set.of()))
				.as("dia exato da antecedência").hasSize(1);
		assertThat(selecionar(extintor(HOJE.plusDays(ANTECEDENCIA + 1), LONGE, LONGE), Set.of()))
				.as("véspera da antecedência").isEmpty();
		assertThat(selecionar(extintor(HOJE, LONGE, LONGE), Set.of())).as("vence hoje").singleElement()
				.extracting(AlertaPendente::fase).isEqualTo(FaseAlerta.ANTECIPADO);
	}

	@Test
	void vencimentoPassadoEntraComoVencido() {
		assertThat(selecionar(extintor(LONGE, LONGE, HOJE.minusDays(1)), Set.of())).singleElement()
				.satisfies(a -> {
					assertThat(a.tipo()).isEqualTo(TipoVencimento.INSPECAO);
					assertThat(a.fase()).isEqualTo(FaseAlerta.VENCIDO);
				});
	}

	@Test
	void naoRepeteOQueJaFoiEnviado() {
		ExtintorMonitorado extintor = extintor(HOJE.plusDays(9), LONGE, HOJE.minusDays(3));
		Set<ChaveAlerta> enviados = Set.of(
				new ChaveAlerta(extintor.id(), TipoVencimento.RECARGA, FaseAlerta.ANTECIPADO, HOJE.plusDays(9)),
				new ChaveAlerta(extintor.id(), TipoVencimento.INSPECAO, FaseAlerta.VENCIDO, HOJE.minusDays(3)));

		assertThat(selecionar(extintor, enviados)).isEmpty();
	}

	@Test
	void avisoAntecipadoNaoImpedeOAvisoDeVencido() {
		ExtintorMonitorado extintor = extintor(HOJE.minusDays(1), LONGE, LONGE);
		Set<ChaveAlerta> enviados = Set.of(
				new ChaveAlerta(extintor.id(), TipoVencimento.RECARGA, FaseAlerta.ANTECIPADO, HOJE.minusDays(1)));

		assertThat(selecionar(extintor, enviados)).singleElement().extracting(AlertaPendente::fase)
				.isEqualTo(FaseAlerta.VENCIDO);
	}

	@Test
	void novaDataDeVencimentoGeraNovoAlerta() {
		ExtintorMonitorado extintor = extintor(HOJE.plusDays(5), LONGE, LONGE);
		Set<ChaveAlerta> enviadosParaDataAntiga = Set.of(
				new ChaveAlerta(extintor.id(), TipoVencimento.RECARGA, FaseAlerta.ANTECIPADO, HOJE.minusYears(1)));

		assertThat(selecionar(extintor, enviadosParaDataAntiga)).hasSize(1);
	}

	@Test
	void osTresTiposSaoAvaliados() {
		assertThat(selecionar(extintor(HOJE.plusDays(1), HOJE.plusDays(2), HOJE.minusDays(1)), Set.of()))
				.extracting(AlertaPendente::tipo).containsExactlyInAnyOrder(TipoVencimento.values());
	}
}
