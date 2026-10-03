package com.demo.sipe.ocorrencias.application.port.out;

import com.demo.sipe.ocorrencias.domain.model.Ocorrencia;

public interface OcorrenciaRepositoryPort {

    void salvar(Ocorrencia ocorrencia);
}
