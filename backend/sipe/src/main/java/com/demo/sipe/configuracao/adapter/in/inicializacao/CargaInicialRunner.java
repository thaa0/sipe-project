package com.demo.sipe.configuracao.adapter.in.inicializacao;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.demo.sipe.configuracao.application.port.in.ExecutarCargaInicialUseCase;

/**
 * Dispara a carga inicial na subida da aplicação.
 */
@Component
class CargaInicialRunner implements ApplicationRunner {

    private final ExecutarCargaInicialUseCase cargaInicial;

    CargaInicialRunner(ExecutarCargaInicialUseCase cargaInicial) {
        this.cargaInicial = cargaInicial;
    }

    @Override
    public void run(ApplicationArguments args) {
        cargaInicial.executar();
    }
}
