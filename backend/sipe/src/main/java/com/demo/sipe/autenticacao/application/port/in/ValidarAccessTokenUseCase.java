package com.demo.sipe.autenticacao.application.port.in;

import com.demo.sipe.compartilhado.domain.acesso.UsuarioAutenticado;

public interface ValidarAccessTokenUseCase {

    UsuarioAutenticado validar(String accessToken);
}
