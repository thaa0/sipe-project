package com.demo.sipe.configuracao.application.port.in;

import com.demo.sipe.configuracao.domain.model.Configuracao;

public interface AtualizarFrequenciaInspecaoUseCase {

    Configuracao atualizar(Integer frequenciaInspecaoDias);
}
