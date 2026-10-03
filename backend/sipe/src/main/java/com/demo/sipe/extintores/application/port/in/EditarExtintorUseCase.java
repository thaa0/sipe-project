package com.demo.sipe.extintores.application.port.in;

import java.util.UUID;

import com.demo.sipe.extintores.domain.model.DadosBrutosExtintor;

public interface EditarExtintorUseCase {

    /**
     * Substitui os dados do extintor (mesmas validações do cadastro) e recalcula vencimentos e situação.
     * O UUID não muda, então o QR impresso continua válido.
     */
    ExtintorDetalhado editar(UUID idExtintor, DadosBrutosExtintor dados);
}
