package com.demo.sipe.checklist.adapter.in.web;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.demo.sipe.checklist.application.port.in.AlterarSituacaoItemChecklistUseCase;
import com.demo.sipe.checklist.application.port.in.CadastrarItemChecklistUseCase;
import com.demo.sipe.checklist.application.port.in.EditarItemChecklistUseCase;
import com.demo.sipe.checklist.application.port.in.ListarItensChecklistUseCase;
import com.demo.sipe.checklist.application.port.in.ReordenarChecklistUseCase;
import com.demo.sipe.compartilhado.domain.acesso.Permissao;
import com.demo.sipe.compartilhado.domain.acesso.RequerPermissao;
import com.demo.sipe.compartilhado.domain.acesso.UsuarioAutenticado;

@RestController
@RequestMapping("/api/v1/checklist/itens")
@RequerPermissao(Permissao.GERENCIAR_CHECKLIST)
class ChecklistController {

    private final ListarItensChecklistUseCase listarItens;
    private final CadastrarItemChecklistUseCase cadastrarItem;
    private final EditarItemChecklistUseCase editarItem;
    private final ReordenarChecklistUseCase reordenar;
    private final AlterarSituacaoItemChecklistUseCase alterarSituacao;

    ChecklistController(ListarItensChecklistUseCase listarItens, CadastrarItemChecklistUseCase cadastrarItem,
            EditarItemChecklistUseCase editarItem, ReordenarChecklistUseCase reordenar,
            AlterarSituacaoItemChecklistUseCase alterarSituacao) {
        this.listarItens = listarItens;
        this.cadastrarItem = cadastrarItem;
        this.editarItem = editarItem;
        this.reordenar = reordenar;
        this.alterarSituacao = alterarSituacao;
    }

    /** Admin e Gestor veem todos (ou só ativos); o Inspetor só os ativos. */
    @GetMapping
    @RequerPermissao(Permissao.CONSULTAR_CHECKLIST)
    List<ItemChecklistResposta> listar(@RequestParam(name = "somente_ativos", defaultValue = "true") boolean somenteAtivos,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return listarItens.listar(somenteAtivos, usuario.perfil()).stream().map(ItemChecklistResposta::de).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ItemChecklistResposta cadastrar(@RequestBody DescricaoRequisicao requisicao) {
        return ItemChecklistResposta.de(cadastrarItem.cadastrar(requisicao.descricao()));
    }

    @PutMapping("/ordem")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void reordenar(@RequestBody OrdemRequisicao requisicao) {
        reordenar.reordenar(requisicao.idsEmOrdem());
    }

    @PutMapping("/{idItem}")
    ItemChecklistResposta editar(@PathVariable UUID idItem, @RequestBody DescricaoRequisicao requisicao) {
        return ItemChecklistResposta.de(editarItem.editar(idItem, requisicao.descricao()));
    }

    @PatchMapping("/{idItem}/ativo")
    ItemChecklistResposta alterarSituacao(@PathVariable UUID idItem, @RequestBody SituacaoRequisicao requisicao) {
        return ItemChecklistResposta.de(alterarSituacao.alterar(idItem, requisicao.ativo()));
    }
}
