package com.demo.sipe.inspecoes.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.inspecoes.domain.exception.ChecklistIncompletoException;
import com.demo.sipe.inspecoes.domain.exception.ChecklistVazioException;
import com.demo.sipe.inspecoes.domain.exception.DadosInspecaoInvalidosException;

class InspecaoTests {

	private static final OffsetDateTime AGORA = OffsetDateTime.parse("2026-10-03T15:00:00Z");
	private static final ItemDoChecklist LACRE = new ItemDoChecklist(UUID.randomUUID(), "Lacre intacto", 1);
	private static final ItemDoChecklist MANOMETRO = new ItemDoChecklist(UUID.randomUUID(), "Manômetro no verde", 2);
	private static final List<ItemDoChecklist> CHECKLIST = List.of(LACRE, MANOMETRO);

	private static DadosInspecao dados(RespostaItem... respostas) {
		return new DadosInspecao(UUID.randomUUID(), AGORA.minusHours(1), null, null, null, List.of(respostas));
	}

	@Test
	void registraComTextoDaEpocaStatusCalculadoEIdDoServidor() {
		UUID inspetor = UUID.randomUUID();
		DadosInspecao dados = dados(new RespostaItem(MANOMETRO.idItemChecklist(), StatusItem.NAO_CONFORME, "Baixo"),
				new RespostaItem(LACRE.idItemChecklist(), StatusItem.CONFORME, null));

		Inspecao inspecao = Inspecao.registrar(dados, CHECKLIST, inspetor, Optional.empty(), AGORA);

		assertThat(inspecao.getId()).isNotNull();
		assertThat(inspecao.getInspetorId()).isEqualTo(inspetor);
		assertThat(inspecao.getExtintorId()).isEqualTo(dados.extintorId());
		assertThat(inspecao.getStatusGeral()).isEqualTo(StatusGeral.NAO_CONFORME);
		assertThat(inspecao.getCriadoEm()).isEqualTo(AGORA);
		assertThat(inspecao.getDataInspecao()).isEqualTo(dados.dataInspecao());
		assertThat(inspecao.getItens()).extracting(ItemInspecionado::descricaoItem)
				.containsExactly("Lacre intacto", "Manômetro no verde");
		assertThat(inspecao.getFoto()).isEmpty();
	}

	@Test
	void itemSemRespostaDeixaChecklistIncompleto() {
		var erro = catchThrowableOfType(ChecklistIncompletoException.class, () -> Inspecao.registrar(
				dados(new RespostaItem(LACRE.idItemChecklist(), StatusItem.CONFORME, null)), CHECKLIST,
				UUID.randomUUID(), Optional.empty(), AGORA));

		assertThat(erro.getCodigo()).isEqualTo("CHECKLIST_INCOMPLETO");
		assertThat(erro.getDetalhes()).extracting(DetalheErro::mensagem).containsExactly(
				"Responda o item: Manômetro no verde");
	}

	@Test
	void itemForaDoChecklistAtivoEhRecusado() {
		var erro = catchThrowableOfType(DadosInspecaoInvalidosException.class, () -> Inspecao.registrar(
				dados(new RespostaItem(LACRE.idItemChecklist(), StatusItem.CONFORME, null),
						new RespostaItem(MANOMETRO.idItemChecklist(), StatusItem.CONFORME, null),
						new RespostaItem(UUID.randomUUID(), StatusItem.CONFORME, null)),
				CHECKLIST, UUID.randomUUID(), Optional.empty(), AGORA));

		assertThat(erro.getDetalhes()).extracting(DetalheErro::campo).containsExactly("itens[2].item_checklist_id");
	}

	@Test
	void semItensAtivosNaoRegistra() {
		assertThatThrownBy(() -> Inspecao.registrar(dados(), List.of(), UUID.randomUUID(), Optional.empty(), AGORA))
				.isInstanceOf(ChecklistVazioException.class);
	}
}
