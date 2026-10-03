package com.demo.sipe.inspecoes.adapter.out.usuarios;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.demo.sipe.inspecoes.application.port.out.UsuariosInspecaoPort;
import com.demo.sipe.usuarios.application.port.in.ConsultarUsuarioUseCase;

@Component
class UsuariosInspecaoAdapter implements UsuariosInspecaoPort {

    private final ConsultarUsuarioUseCase consultarUsuario;

    UsuariosInspecaoAdapter(ConsultarUsuarioUseCase consultarUsuario) {
        this.consultarUsuario = consultarUsuario;
    }

    /** Uma consulta por inspetor distinto: numa página do histórico costumam ser poucos. */
    @Override
    public Map<UUID, String> nomes(Collection<UUID> ids) {
        Map<UUID, String> nomes = new HashMap<>();
        ids.forEach(id -> consultarUsuario.buscarPorId(id).ifPresent(u -> nomes.put(id, u.getNome())));
        return nomes;
    }
}
