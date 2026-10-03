package com.demo.sipe.notificacao.adapter.out.usuarios;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.demo.sipe.notificacao.application.port.out.UsuariosNotificacaoPort;
import com.demo.sipe.usuarios.application.port.in.ConsultarUsuarioUseCase;
import com.demo.sipe.usuarios.domain.model.Usuario;

@Component
class UsuariosNotificacaoAdapter implements UsuariosNotificacaoPort {

    private final ConsultarUsuarioUseCase consultarUsuario;

    UsuariosNotificacaoAdapter(ConsultarUsuarioUseCase consultarUsuario) {
        this.consultarUsuario = consultarUsuario;
    }

    @Override
    public List<String> emailsGestoresAtivos() {
        return consultarUsuario.ativosDoPerfil(Perfil.GESTOR).stream().map(Usuario::getEmail).toList();
    }

    @Override
    public Optional<Contato> contato(UUID idUsuario) {
        return consultarUsuario.buscarPorId(idUsuario).map(u -> new Contato(u.getNome(), u.getEmail()));
    }
}
