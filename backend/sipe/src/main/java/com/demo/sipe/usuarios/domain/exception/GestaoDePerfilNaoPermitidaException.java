package com.demo.sipe.usuarios.domain.exception;

import com.demo.sipe.compartilhado.domain.exception.AcessoNegadoException;

/**
 * O solicitante não está acima do perfil alvo na hierarquia Admin → Gestor → Inspetor.
 */
public class GestaoDePerfilNaoPermitidaException extends AcessoNegadoException {

    public GestaoDePerfilNaoPermitidaException() {
        super("ACESSO_NEGADO", "Você não tem permissão para gerenciar usuários deste perfil.");
    }
}
