package com.demo.sipe.autenticacao.application.port.out;

import java.util.UUID;

import com.demo.sipe.compartilhado.domain.acesso.UsuarioAutenticado;
import com.demo.sipe.autenticacao.domain.model.UsuarioAutenticavel;

/**
 * Emissão e validação dos tokens (stateless).
 * As validações lançam TokenInvalidoException ou TokenExpiradoException.
 */
public interface TokenPort {

    String gerarAccessToken(UsuarioAutenticavel usuario);

    String gerarRefreshToken(UsuarioAutenticavel usuario);

    UsuarioAutenticado validarAccessToken(String token);

    UUID validarRefreshToken(String token);
}
