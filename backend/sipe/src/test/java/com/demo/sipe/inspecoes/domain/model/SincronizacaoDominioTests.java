package com.demo.sipe.inspecoes.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.inspecoes.domain.exception.DadosInspecaoInvalidosException;
import com.demo.sipe.inspecoes.domain.exception.ItemDesconhecidoException;
import com.demo.sipe.inspecoes.domain.model.DadosBrutosInspecao.RespostaBruta;

class SincronizacaoDominioTests {

	private static final UUID LACRE = UUID.randomUUID();
	private static final UUID MANOMETRO = UUID.randomUUID();
	private static final Map<UUID, String> DESCRICOES = Map.of(LACRE, "Lacre (texto atual)", MANOMETRO, "Manômetro");

	@Test
	void converteAPendenciaDoAparelho() {
		DadosSincronizacao dados = RegrasRegistroInspecao.converterSincronizacao(new DadosBrutosSincronizacao(
				" EXT-9 ", "cod_manual", "2026-10-03T08:00:00-03:00", null, null, "2026-09-30",
				List.of(new RespostaBruta(LACRE.toString(), "nao_conforme", "Rompido"))));

		assertThat(dados.identificador()).isEqualTo("EXT-9");
		assertThat(dados.origem()).isEqualTo(OrigemIdentificador.COD_MANUAL);
		assertThat(dados.statusGeral()).isEqualTo(StatusGeral.NAO_CONFORME);
		assertThat(dados.testeHidrostaticoRealizadoEm()).hasToString("2026-09-30");
	}

	@Test
	void exigeIdentificadorOrigemValidaERespostas() {
		var erro = catchThrowableOfType(DadosInspecaoInvalidosException.class,
				() -> RegrasRegistroInspecao.converterSincronizacao(new DadosBrutosSincronizacao(" ", "nfc",
						"2026-10-03T08:00:00-03:00", null, null, null, List.of())));

		assertThat(erro.getDetalhes()).extracting(DetalheErro::campo)
				.containsExactlyInAnyOrder("identificador_extintor", "origem_identificador", "respostas");
	}

	@Test
	void naoExigeCobrirOsItensAtivosEGravaOTextoVigente() {
		DadosSincronizacao dados = new DadosSincronizacao("x", OrigemIdentificador.QR_ID,
				OffsetDateTime.parse("2026-10-02T23:30:00-03:00"), null, null, null,
				List.of(new RespostaItem(LACRE, StatusItem.CONFORME, null)));
		UUID extintor = UUID.randomUUID();

		Inspecao inspecao = Inspecao.sincronizada(dados, extintor, DESCRICOES, UUID.randomUUID(), Optional.empty(),
				OffsetDateTime.parse("2026-10-03T12:00:00Z"));

		assertThat(inspecao.getExtintorId()).isEqualTo(extintor);
		assertThat(inspecao.getItens()).singleElement().extracting(ItemInspecionado::descricaoItem)
				.isEqualTo("Lacre (texto atual)");
		assertThat(inspecao.getStatusGeral()).isEqualTo(StatusGeral.CONFORME);
		assertThat(inspecao.efeitosNoExtintor(ZoneId.of("America/Bahia")).dataInspecao())
				.as("dia da inspeção no fuso do campus").hasToString("2026-10-02");
	}

	@Test
	void itemInexistenteNoChecklistEhRecusado() {
		DadosSincronizacao dados = new DadosSincronizacao("x", OrigemIdentificador.QR_ID, OffsetDateTime.now(), null,
				null, null, List.of(new RespostaItem(UUID.randomUUID(), StatusItem.CONFORME, null)));

		var erro = catchThrowableOfType(ItemDesconhecidoException.class, () -> Inspecao.sincronizada(dados,
				UUID.randomUUID(), DESCRICOES, UUID.randomUUID(), Optional.empty(), OffsetDateTime.now()));

		assertThat(erro.getCodigo()).isEqualTo("ITEM_DESCONHECIDO");
		assertThat(erro.getDetalhes()).extracting(DetalheErro::campo).containsExactly("respostas[0].item_checklist_id");
	}
}
