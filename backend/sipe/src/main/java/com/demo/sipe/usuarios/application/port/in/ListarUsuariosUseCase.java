package com.demo.sipe.usuarios.application.port.in;

import java.util.List;

import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.demo.sipe.usuarios.domain.model.Usuario;

public interface ListarUsuariosUseCase {

    /**
     * Lista, em ordem de nome, os usuários de um perfil que o solicitante gerencia.
     */
    List<Usuario> listar(Perfil perfil, Solicitante solicitante);
}
