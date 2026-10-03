package com.demo.sipe.autenticacao.application.service;

import com.demo.sipe.autenticacao.application.port.in.AutorizarUseCase;
import com.demo.sipe.compartilhado.domain.acesso.Permissao;
import com.demo.sipe.compartilhado.domain.acesso.UsuarioAutenticado;

/**
 * Decide o acesso pela matriz de permissões, usando o perfil do token (stateless).
 */
public class AutorizarService implements AutorizarUseCase {

    @Override
    public boolean permite(UsuarioAutenticado usuario, Permissao permissao) {
        return usuario != null && permissao.permite(usuario.perfil());
    }
}
