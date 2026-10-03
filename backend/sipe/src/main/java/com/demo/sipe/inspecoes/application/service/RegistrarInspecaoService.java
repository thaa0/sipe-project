package com.demo.sipe.inspecoes.application.service;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.UUID;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.compartilhado.domain.foto.FotoJpeg;
import com.demo.sipe.extintores.domain.exception.ExtintorNaoEncontradoException;
import com.demo.sipe.inspecoes.application.port.in.RegistrarInspecaoUseCase;
import com.demo.sipe.inspecoes.application.port.out.ChecklistInspecaoPort;
import com.demo.sipe.inspecoes.application.port.out.ExtintoresInspecaoPort;
import com.demo.sipe.inspecoes.application.port.out.InspecaoRepositoryPort;
import com.demo.sipe.inspecoes.domain.model.DadosBrutosInspecao;
import com.demo.sipe.inspecoes.domain.model.DadosInspecao;
import com.demo.sipe.inspecoes.domain.model.Inspecao;
import com.demo.sipe.inspecoes.domain.model.RegrasRegistroInspecao;

public class RegistrarInspecaoService implements RegistrarInspecaoUseCase {

    private final ExtintoresInspecaoPort extintores;
    private final ChecklistInspecaoPort checklist;
    private final InspecaoRepositoryPort inspecoes;
    private final Clock relogio;
    private final ZoneId fusoHorario;

    public RegistrarInspecaoService(ExtintoresInspecaoPort extintores, ChecklistInspecaoPort checklist,
            InspecaoRepositoryPort inspecoes, Clock relogio, ZoneId fusoHorario) {
        this.extintores = extintores;
        this.checklist = checklist;
        this.inspecoes = inspecoes;
        this.relogio = relogio;
        this.fusoHorario = fusoHorario;
    }

    @Override
    @Transactional
    public Inspecao registrar(UUID idInspetor, DadosBrutosInspecao brutos, byte[] foto) {
        DadosInspecao dados = RegrasRegistroInspecao.converter(brutos);
        extintores.ativoPorId(dados.extintorId()).orElseThrow(ExtintorNaoEncontradoException::new);
        Inspecao inspecao = Inspecao.registrar(dados, checklist.itensAtivos(), idInspetor, FotoJpeg.opcional(foto),
                OffsetDateTime.now(relogio));
        inspecoes.salvar(inspecao);
        extintores.aplicarInspecao(dados.extintorId(),
                dados.dataInspecao().atZoneSameInstant(fusoHorario).toLocalDate(), dados.recargaRealizadaEm(),
                dados.testeHidrostaticoRealizadoEm());
        return inspecao;
    }
}
