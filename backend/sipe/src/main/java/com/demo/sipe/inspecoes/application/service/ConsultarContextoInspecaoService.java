package com.demo.sipe.inspecoes.application.service;

import java.util.Optional;
import java.util.UUID;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.extintores.domain.exception.ExtintorNaoEncontradoException;
import com.demo.sipe.inspecoes.application.port.in.ConsultarContextoInspecaoUseCase;
import com.demo.sipe.inspecoes.application.port.out.ChecklistInspecaoPort;
import com.demo.sipe.inspecoes.application.port.out.ExtintoresInspecaoPort;
import com.demo.sipe.inspecoes.domain.model.ContextoInspecao;
import com.demo.sipe.inspecoes.domain.model.ExtintorInspecionavel;

public class ConsultarContextoInspecaoService implements ConsultarContextoInspecaoUseCase {

    private final ExtintoresInspecaoPort extintores;
    private final ChecklistInspecaoPort checklist;

    public ConsultarContextoInspecaoService(ExtintoresInspecaoPort extintores, ChecklistInspecaoPort checklist) {
        this.extintores = extintores;
        this.checklist = checklist;
    }

    @Override
    @Transactional(readOnly = true)
    public ContextoInspecao porId(UUID idExtintor) {
        return contexto(extintores.ativoPorId(idExtintor));
    }

    @Override
    @Transactional(readOnly = true)
    public ContextoInspecao porCodigo(String codExtintor) {
        return contexto(extintores.ativoPorCodigo(codExtintor));
    }

    private ContextoInspecao contexto(Optional<ExtintorInspecionavel> extintor) {
        return new ContextoInspecao(extintor.orElseThrow(ExtintorNaoEncontradoException::new), checklist.itensAtivos());
    }
}
