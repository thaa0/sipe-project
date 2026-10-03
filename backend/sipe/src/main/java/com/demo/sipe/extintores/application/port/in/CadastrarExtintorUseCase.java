package com.demo.sipe.extintores.application.port.in;

import com.demo.sipe.extintores.domain.model.DadosBrutosExtintor;

public interface CadastrarExtintorUseCase {

    /**
     * Cadastra um extintor a partir dos campos do formulário (datas AAAA-MM-DD).
     *
     * @throws com.demo.sipe.extintores.domain.exception.DadosExtintorInvalidosException campos inválidos
     * @throws com.demo.sipe.extintores.domain.exception.CodExtintorDuplicadoException código já usado
     */
    ExtintorDetalhado cadastrar(DadosBrutosExtintor dados);
}
