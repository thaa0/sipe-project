package com.demo.sipe.autenticacao.application.port.in;

import com.demo.sipe.compartilhado.domain.acesso.Permissao;
import com.demo.sipe.compartilhado.domain.acesso.UsuarioAutenticado;

public interface AutorizarUseCase {

    boolean permite(UsuarioAutenticado usuario, Permissao permissao);
}
