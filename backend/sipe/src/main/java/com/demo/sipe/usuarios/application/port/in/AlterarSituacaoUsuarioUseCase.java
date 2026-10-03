package com.demo.sipe.usuarios.application.port.in;

import java.util.UUID;

import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.demo.sipe.usuarios.domain.model.Usuario;

/**
 * Ativa ou desativa um usuário do perfil que o solicitante gerencia. Idempotente.
 */
public interface AlterarSituacaoUsuarioUseCase {

    Usuario alterar(AlterarSituacaoComando comando);

    record AlterarSituacaoComando(UUID idUsuario, Perfil perfil, Boolean ativo, Solicitante solicitante) {
    }
}
