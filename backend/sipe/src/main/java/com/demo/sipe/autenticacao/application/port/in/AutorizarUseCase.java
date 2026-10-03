package com.demo.sipe.autenticacao.application.port.in;

import com.demo.sipe.autenticacao.domain.model.Permissao;
import com.demo.sipe.autenticacao.domain.model.UsuarioAutenticado;

public interface AutorizarUseCase {

    boolean permite(UsuarioAutenticado usuario, Permissao permissao);
}
