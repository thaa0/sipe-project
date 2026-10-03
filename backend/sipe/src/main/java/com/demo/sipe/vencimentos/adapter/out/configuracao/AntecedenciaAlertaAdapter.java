package com.demo.sipe.vencimentos.adapter.out.configuracao;

import org.springframework.stereotype.Component;

import com.demo.sipe.configuracao.application.port.in.ConsultarConfiguracaoUseCase;
import com.demo.sipe.vencimentos.application.port.out.AntecedenciaAlertaPort;

@Component
class AntecedenciaAlertaAdapter implements AntecedenciaAlertaPort {

    private final ConsultarConfiguracaoUseCase configuracao;

    AntecedenciaAlertaAdapter(ConsultarConfiguracaoUseCase configuracao) {
        this.configuracao = configuracao;
    }

    @Override
    public int dias() {
        return configuracao.consultar().getDiasAntecedenciaAlerta();
    }
}
