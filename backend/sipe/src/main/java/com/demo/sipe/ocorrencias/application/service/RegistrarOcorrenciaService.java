package com.demo.sipe.ocorrencias.application.service;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.UUID;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.compartilhado.domain.foto.FotoJpeg;
import com.demo.sipe.extintores.domain.exception.ExtintorNaoEncontradoException;
import com.demo.sipe.ocorrencias.application.port.in.RegistrarOcorrenciaUseCase;
import com.demo.sipe.ocorrencias.application.port.out.EventosOcorrenciaPort;
import com.demo.sipe.ocorrencias.application.port.out.ExtintoresOcorrenciaPort;
import com.demo.sipe.ocorrencias.application.port.out.OcorrenciaRepositoryPort;
import com.demo.sipe.ocorrencias.domain.model.DadosBrutosOcorrencia;
import com.demo.sipe.ocorrencias.domain.model.DadosOcorrencia;
import com.demo.sipe.ocorrencias.domain.model.Ocorrencia;
import com.demo.sipe.ocorrencias.domain.model.OcorrenciaRegistrada;
import com.demo.sipe.ocorrencias.domain.model.RegrasRegistroOcorrencia;

public class RegistrarOcorrenciaService implements RegistrarOcorrenciaUseCase {

    private final OcorrenciaRepositoryPort ocorrencias;
    private final ExtintoresOcorrenciaPort extintores;
    private final EventosOcorrenciaPort eventos;
    private final Clock relogio;

    public RegistrarOcorrenciaService(OcorrenciaRepositoryPort ocorrencias, ExtintoresOcorrenciaPort extintores,
            EventosOcorrenciaPort eventos, Clock relogio) {
        this.ocorrencias = ocorrencias;
        this.extintores = extintores;
        this.eventos = eventos;
        this.relogio = relogio;
    }

    @Override
    @Transactional
    public Ocorrencia registrar(UUID idUsuario, DadosBrutosOcorrencia brutos, byte[] foto) {
        DadosOcorrencia dados = RegrasRegistroOcorrencia.converter(brutos);
        if (!extintores.estaAtivo(dados.extintorId())) {
            throw new ExtintorNaoEncontradoException();
        }
        Ocorrencia ocorrencia = Ocorrencia.registrar(dados, idUsuario, FotoJpeg.opcional(foto),
                OffsetDateTime.now(relogio));
        ocorrencias.salvar(ocorrencia);
        switch (dados.tipo().getEfeito()) {
            case PENDENTE_RECARGA -> extintores.marcarPendenteRecarga(dados.extintorId());
            case DESATIVAR -> extintores.desativar(dados.extintorId());
            case NENHUM -> {
            }
        }
        eventos.publicar(OcorrenciaRegistrada.de(ocorrencia));
        return ocorrencia;
    }
}
