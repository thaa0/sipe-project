package com.demo.sipe.extintores.adapter.in.web;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.demo.sipe.compartilhado.domain.acesso.Permissao;
import com.demo.sipe.compartilhado.domain.acesso.RequerPermissao;
import com.demo.sipe.extintores.application.port.in.CadastrarExtintorUseCase;

@RestController
@RequestMapping("/api/v1/extintores")
@RequerPermissao(Permissao.GERENCIAR_EXTINTORES)
class ExtintoresController {

    private final CadastrarExtintorUseCase cadastrarExtintor;

    ExtintoresController(CadastrarExtintorUseCase cadastrarExtintor) {
        this.cadastrarExtintor = cadastrarExtintor;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ExtintorResposta cadastrar(@RequestBody NovoExtintorRequisicao requisicao) {
        return ExtintorResposta.de(cadastrarExtintor.cadastrar(requisicao.paraDados()));
    }
}
