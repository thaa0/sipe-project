package com.demo.sipe.qretiquetas.application.service;

import java.util.UUID;

import com.demo.sipe.extintores.domain.exception.ExtintorNaoEncontradoException;
import com.demo.sipe.qretiquetas.application.port.in.GerarQrCodeUseCase;
import com.demo.sipe.qretiquetas.application.port.out.ExtintorCadastradoPort;
import com.demo.sipe.qretiquetas.application.port.out.GeradorQrCodePort;

public class GerarQrCodeService implements GerarQrCodeUseCase {

    static final int LADO_PIXELS = 512;

    private final ExtintorCadastradoPort extintores;
    private final GeradorQrCodePort gerador;

    public GerarQrCodeService(ExtintorCadastradoPort extintores, GeradorQrCodePort gerador) {
        this.extintores = extintores;
        this.gerador = gerador;
    }

    @Override
    public byte[] gerarPng(UUID idExtintor) {
        if (!extintores.existe(idExtintor)) {
            throw new ExtintorNaoEncontradoException();
        }
        return gerador.gerarPng(idExtintor.toString(), LADO_PIXELS);
    }
}
