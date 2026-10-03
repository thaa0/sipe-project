package com.demo.sipe.checklist.application.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;

import com.demo.sipe.checklist.application.port.out.ItemChecklistRepositoryPort;
import com.demo.sipe.checklist.domain.exception.ListagemChecklistNaoPermitidaException;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;

class ListarItensChecklistServiceTests {

	private final ItemChecklistRepositoryPort itens = mock(ItemChecklistRepositoryPort.class);
	private final ListarItensChecklistService servico = new ListarItensChecklistService(itens);

	@Test
	void inspetorSoListaAtivos() {
		servico.listar(true, Perfil.INSPETOR);
		verify(itens).listar(true);

		assertThatThrownBy(() -> servico.listar(false, Perfil.INSPETOR))
				.isInstanceOf(ListagemChecklistNaoPermitidaException.class);
	}

	@Test
	void gestorListaTodos() {
		servico.listar(false, Perfil.GESTOR);
		verify(itens).listar(false);
	}
}
