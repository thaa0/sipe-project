package com.demo.sipe.usuarios.adapter.in.web;

import com.demo.sipe.compartilhado.domain.acesso.UsuarioAutenticado;
import com.demo.sipe.usuarios.application.port.in.Solicitante;

final class Solicitantes {

    private Solicitantes() {
    }

    static Solicitante de(UsuarioAutenticado usuario) {
        return new Solicitante(usuario.idUsuario(), usuario.perfil());
    }
}
