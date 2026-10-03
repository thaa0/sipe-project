package com.demo.sipe.configuracao.application.port.in;

import com.demo.sipe.configuracao.domain.model.Configuracao;

/**
 * Atualização parcial da configuração da instância: só altera os campos informados.
 */
public interface AtualizarConfiguracaoUseCase {

    Configuracao atualizar(AtualizarConfiguracaoComando comando);

    /**
     * @param frequenciaInspecaoDias novo intervalo de inspeção, ou null para manter
     * @param diasAntecedenciaAlerta nova antecedência do alerta, ou null para manter
     */
    record AtualizarConfiguracaoComando(Integer frequenciaInspecaoDias, Integer diasAntecedenciaAlerta) {
    }
}
