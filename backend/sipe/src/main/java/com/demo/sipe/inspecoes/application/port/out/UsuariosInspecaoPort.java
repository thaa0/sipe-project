package com.demo.sipe.inspecoes.application.port.out;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;

/**
 * Quem registrou as inspeções (módulo usuarios).
 */
public interface UsuariosInspecaoPort {

    /** Nome de cada usuário encontrado entre os ids informados. */
    Map<UUID, String> nomes(Collection<UUID> ids);
}
