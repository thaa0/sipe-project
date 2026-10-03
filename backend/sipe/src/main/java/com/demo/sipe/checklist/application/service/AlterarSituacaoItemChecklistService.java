package com.demo.sipe.checklist.application.service;

import java.util.List;
import java.util.UUID;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.checklist.application.port.in.AlterarSituacaoItemChecklistUseCase;
import com.demo.sipe.checklist.application.port.out.ItemChecklistRepositoryPort;
import com.demo.sipe.checklist.domain.exception.ItemChecklistNaoEncontradoException;
import com.demo.sipe.checklist.domain.model.ItemChecklist;
import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.compartilhado.domain.exception.RegraNegocioException;

public class AlterarSituacaoItemChecklistService implements AlterarSituacaoItemChecklistUseCase {

    private final ItemChecklistRepositoryPort itens;

    public AlterarSituacaoItemChecklistService(ItemChecklistRepositoryPort itens) {
        this.itens = itens;
    }

    @Override
    @Transactional
    public ItemChecklist alterar(UUID idItem, Boolean ativo) {
        if (ativo == null) {
            String mensagem = "Informe se o item fica ativo (true) ou inativo (false).";
            throw new RegraNegocioException("DADOS_INVALIDOS", mensagem, List.of(new DetalheErro("ativo", mensagem)));
        }
        ItemChecklist item = itens.buscarPorId(idItem).orElseThrow(ItemChecklistNaoEncontradoException::new);
        if (item.isAtivo() == ativo) {
            return item;
        }
        ItemChecklist alterado = ativo ? item.comSituacao(true).naOrdem(itens.maiorOrdem() + 1) : item.comSituacao(false);
        return itens.salvar(alterado);
    }
}
