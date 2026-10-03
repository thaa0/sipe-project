package com.demo.sipe.configuracao.application.port.in;

import com.demo.sipe.configuracao.domain.model.PlantaBaixa;

public interface EnviarPlantaBaixaUseCase {

    /** Grava (ou substitui) a planta. 422 FORMATO_INVALIDO ou ARQUIVO_MUITO_GRANDE quando não aceita. */
    PlantaBaixa enviar(byte[] imagem);
}
