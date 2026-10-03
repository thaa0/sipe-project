package com.demo.sipe.autenticacao;

import java.util.UUID;

import com.demo.sipe.usuarios.Perfil;
import com.demo.sipe.usuarios.Usuario;

import jakarta.validation.constraints.NotBlank;

/**
 * Corpos de requisição e resposta dos endpoints de autenticação.
 */
final class AutenticacaoDtos {

    private AutenticacaoDtos() {
    }

    record LoginRequisicao(@NotBlank String email, @NotBlank String senha) {
    }

    record RefreshRequisicao(@NotBlank String refreshToken) {
    }

    record UsuarioResumo(UUID idUsuario, String nome, Perfil perfil) {

        static UsuarioResumo de(Usuario usuario) {
            return new UsuarioResumo(usuario.getId(), usuario.getNome(), usuario.getPerfil());
        }
    }

    record LoginResposta(String accessToken, String refreshToken, UsuarioResumo usuario) {
    }

    record TokensResposta(String accessToken, String refreshToken) {
    }

    record UsuarioLogadoResposta(UUID idUsuario, String nome, String email, Perfil perfil) {

        static UsuarioLogadoResposta de(Usuario usuario) {
            return new UsuarioLogadoResposta(usuario.getId(), usuario.getNome(), usuario.getEmail(),
                    usuario.getPerfil());
        }
    }
}
