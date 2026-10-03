package com.demo.sipe;

import java.util.List;
import java.util.UUID;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import com.demo.sipe.compartilhado.domain.acesso.UsuarioAutenticado;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;

/**
 * Autentica uma requisição do MockMvc com o mesmo principal que o filtro JWT produz.
 */
public final class SegurancaTeste {

	private SegurancaTeste() {
	}

	public static RequestPostProcessor comoPerfil(Perfil perfil) {
		return comoUsuario(UUID.randomUUID(), perfil);
	}

	/** Para operações que gravam o usuário do token (ex.: inspetor da inspeção, com FK para usuario). */
	public static RequestPostProcessor comoUsuario(UUID idUsuario, Perfil perfil) {
		UsuarioAutenticado usuario = new UsuarioAutenticado(idUsuario, perfil);
		return SecurityMockMvcRequestPostProcessors.authentication(UsernamePasswordAuthenticationToken.authenticated(
				usuario, null, List.of(new SimpleGrantedAuthority("ROLE_" + perfil.name()))));
	}
}
