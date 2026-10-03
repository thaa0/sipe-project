package com.demo.sipe.configuracao.adapter.out.usuarios;

import org.springframework.stereotype.Component;

import com.demo.sipe.configuracao.application.port.out.AdminInicialPort;
import com.demo.sipe.configuracao.application.port.out.DadosAdminInicial;
import com.demo.sipe.usuarios.application.port.in.CriarAdminInicialUseCase;
import com.demo.sipe.usuarios.application.port.in.CriarAdminInicialUseCase.CriarAdminInicialComando;

/**
 * Liga a carga inicial ao módulo de usuários pelo port de entrada dele.
 */
@Component
class AdminInicialAdapter implements AdminInicialPort {

    private final CriarAdminInicialUseCase criarAdminInicial;

    AdminInicialAdapter(CriarAdminInicialUseCase criarAdminInicial) {
        this.criarAdminInicial = criarAdminInicial;
    }

    @Override
    public boolean existeAdmin() {
        return criarAdminInicial.existeAdmin();
    }

    @Override
    public void criarAdmin(DadosAdminInicial dados) {
        criarAdminInicial.criarAdminInicial(new CriarAdminInicialComando(dados.nome(), dados.email(), dados.senha()));
    }
}
