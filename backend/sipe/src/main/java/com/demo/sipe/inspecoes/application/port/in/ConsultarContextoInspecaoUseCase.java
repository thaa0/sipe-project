package com.demo.sipe.inspecoes.application.port.in;

import java.util.UUID;

import com.demo.sipe.inspecoes.domain.model.ContextoInspecao;

/**
 * Contexto do formulário de inspeção: o extintor (lido no QR ou digitado) e os itens ativos do checklist.
 * Extintor inexistente ou desativado → ExtintorNaoEncontradoException (404).
 */
public interface ConsultarContextoInspecaoUseCase {

    ContextoInspecao porId(UUID idExtintor);

    ContextoInspecao porCodigo(String codExtintor);
}
