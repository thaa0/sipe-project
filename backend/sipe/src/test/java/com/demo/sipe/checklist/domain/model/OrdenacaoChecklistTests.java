package com.demo.sipe.checklist.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.demo.sipe.checklist.domain.exception.OrdemInvalidaException;

class OrdenacaoChecklistTests {

	private static final OffsetDateTime AGORA = OffsetDateTime.now();

	private final ItemChecklist a = ItemChecklist.novo("Lacre", 1, AGORA);
	private final ItemChecklist b = ItemChecklist.novo("Manômetro", 2, AGORA);
	private final ItemChecklist inativo = ItemChecklist.novo("Antigo", 3, AGORA).comSituacao(false);
	private final ItemChecklist c = ItemChecklist.novo("Mangueira", 4, AGORA);
	private final List<ItemChecklist> todos = List.of(a, b, inativo, c);

	@Test
	void ativosFicamNaNovaOrdemEInativosDepois() {
		List<ItemChecklist> resultado = OrdenacaoChecklist.reordenar(todos, List.of(c.getId(), a.getId(), b.getId()));

		assertThat(resultado).extracting(ItemChecklist::getDescricao)
				.containsExactly("Mangueira", "Lacre", "Manômetro", "Antigo");
		assertThat(resultado).extracting(ItemChecklist::getOrdem).containsExactly(1, 2, 3, 4);
	}

	@Test
	void listaIncompletaEInvalida() {
		assertThatThrownBy(() -> OrdenacaoChecklist.reordenar(todos, List.of(a.getId(), b.getId())))
				.isInstanceOf(OrdemInvalidaException.class);
	}

	@Test
	void idEstranhoOuInativoEInvalido() {
		assertThatThrownBy(() -> OrdenacaoChecklist.reordenar(todos,
				List.of(a.getId(), b.getId(), c.getId(), UUID.randomUUID())))
				.isInstanceOf(OrdemInvalidaException.class);
		assertThatThrownBy(() -> OrdenacaoChecklist.reordenar(todos,
				List.of(a.getId(), b.getId(), inativo.getId())))
				.isInstanceOf(OrdemInvalidaException.class);
	}

	@Test
	void repetidoOuNuloEInvalido() {
		assertThatThrownBy(() -> OrdenacaoChecklist.reordenar(todos,
				List.of(a.getId(), b.getId(), c.getId(), c.getId())))
				.isInstanceOf(OrdemInvalidaException.class)
				.hasMessageContaining("repetidos");
		assertThatThrownBy(() -> OrdenacaoChecklist.reordenar(todos, null))
				.isInstanceOf(OrdemInvalidaException.class);
	}
}
