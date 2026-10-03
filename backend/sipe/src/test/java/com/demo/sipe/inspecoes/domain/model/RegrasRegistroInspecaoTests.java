package com.demo.sipe.inspecoes.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.inspecoes.domain.exception.DadosInspecaoInvalidosException;
import com.demo.sipe.inspecoes.domain.model.DadosBrutosInspecao.RespostaBruta;

class RegrasRegistroInspecaoTests {

	private static final String EXTINTOR = UUID.randomUUID().toString();
	private static final String ITEM = UUID.randomUUID().toString();

	@Test
	void converteDadosValidos() {
		DadosInspecao dados = RegrasRegistroInspecao.converter(new DadosBrutosInspecao(EXTINTOR,
				"2026-10-03T14:30:00-03:00", "  Lacre trocado ", "2026-10-01", null,
				List.of(new RespostaBruta(ITEM, "nao_conforme", " Sem lacre "))));

		assertThat(dados.extintorId()).hasToString(EXTINTOR);
		assertThat(dados.dataInspecao().getOffset().getTotalSeconds()).isEqualTo(-3 * 3600);
		assertThat(dados.observacaoGeral()).isEqualTo("Lacre trocado");
		assertThat(dados.recargaRealizadaEm()).isEqualTo(LocalDate.of(2026, 10, 1));
		assertThat(dados.testeHidrostaticoRealizadoEm()).isNull();
		assertThat(dados.respostas()).containsExactly(
				new RespostaItem(UUID.fromString(ITEM), StatusItem.NAO_CONFORME, "Sem lacre"));
	}

	@Test
	void devolveTodosOsProblemasDeUmaVez() {
		var erro = catchThrowableOfType(DadosInspecaoInvalidosException.class,
				() -> RegrasRegistroInspecao.converter(new DadosBrutosInspecao("nao-uuid", "03/10/2026", null,
						"01-10-2026", "2026-02-30", List.of(new RespostaBruta(ITEM, "ok", null)))));

		assertThat(erro.getCodigo()).isEqualTo("DADOS_INVALIDOS");
		assertThat(erro.getDetalhes()).extracting(DetalheErro::campo).containsExactlyInAnyOrder("extintor_id",
				"data_inspecao", "recarga_realizada_em", "teste_hidrostatico_realizado_em", "itens[0].status");
	}

	@Test
	void exigeExtintorDataEItens() {
		var erro = catchThrowableOfType(DadosInspecaoInvalidosException.class,
				() -> RegrasRegistroInspecao.converter(new DadosBrutosInspecao(null, " ", null, null, null, null)));

		assertThat(erro.getDetalhes()).extracting(DetalheErro::campo)
				.containsExactlyInAnyOrder("extintor_id", "data_inspecao", "itens");
	}

	@Test
	void recusaItemRepetidoEObservacaoLonga() {
		String longa = "x".repeat(RegrasRegistroInspecao.TAMANHO_MAXIMO_OBSERVACAO + 1);
		var erro = catchThrowableOfType(DadosInspecaoInvalidosException.class,
				() -> RegrasRegistroInspecao.converter(new DadosBrutosInspecao(EXTINTOR, "2026-10-03T10:00:00Z",
						longa, null, null, Arrays.asList(new RespostaBruta(ITEM, "conforme", null),
								new RespostaBruta(ITEM, "conforme", null), null))));

		assertThat(erro.getDetalhes()).extracting(DetalheErro::campo)
				.containsExactlyInAnyOrder("observacao_geral", "itens[1].item_checklist_id", "itens[2]");
	}
}
