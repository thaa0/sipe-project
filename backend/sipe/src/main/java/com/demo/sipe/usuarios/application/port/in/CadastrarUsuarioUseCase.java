package com.demo.sipe.usuarios.application.port.in;

import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.demo.sipe.usuarios.domain.model.Usuario;

/**
 * Cadastro de usuário pelo perfil imediatamente acima na hierarquia (Admin → Gestor → Inspetor).
 */
public interface CadastrarUsuarioUseCase {

    Usuario cadastrar(NovoUsuarioComando comando);

    record NovoUsuarioComando(String nome, String email, String senha, Perfil perfil, Solicitante solicitante) {
    }
}
