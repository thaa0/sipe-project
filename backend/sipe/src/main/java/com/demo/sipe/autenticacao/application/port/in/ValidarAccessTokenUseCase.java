package com.demo.sipe.autenticacao.application.port.in;

import com.demo.sipe.autenticacao.domain.model.UsuarioAutenticado;

public interface ValidarAccessTokenUseCase {

    UsuarioAutenticado validar(String accessToken);
}
