package com.demo.sipe.configuracao.application.service;

import java.time.Clock;
import java.time.OffsetDateTime;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.configuracao.application.port.in.EnviarPlantaBaixaUseCase;
import com.demo.sipe.configuracao.application.port.out.PlantaBaixaRepositoryPort;
import com.demo.sipe.configuracao.domain.model.PlantaBaixa;

public class EnviarPlantaBaixaService implements EnviarPlantaBaixaUseCase {

    private final PlantaBaixaRepositoryPort plantas;
    private final long tamanhoMaximoBytes;
    private final Clock relogio;

    public EnviarPlantaBaixaService(PlantaBaixaRepositoryPort plantas, long tamanhoMaximoBytes, Clock relogio) {
        this.plantas = plantas;
        this.tamanhoMaximoBytes = tamanhoMaximoBytes;
        this.relogio = relogio;
    }

    @Override
    @Transactional
    public PlantaBaixa enviar(byte[] imagem) {
        return plantas.salvar(PlantaBaixa.nova(imagem, tamanhoMaximoBytes, OffsetDateTime.now(relogio)));
    }
}
