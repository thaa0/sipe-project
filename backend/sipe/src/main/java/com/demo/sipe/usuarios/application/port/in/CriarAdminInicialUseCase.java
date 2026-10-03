package com.demo.sipe.usuarios.application.port.in;

import com.demo.sipe.usuarios.domain.model.Usuario;

/**
 * Criação do primeiro Admin da instância (carga inicial).
 */
public interface CriarAdminInicialUseCase {

    boolean existeAdmin();

    Usuario criarAdminInicial(CriarAdminInicialComando comando);

    record CriarAdminInicialComando(String nome, String email, String senha) {
    }
}
