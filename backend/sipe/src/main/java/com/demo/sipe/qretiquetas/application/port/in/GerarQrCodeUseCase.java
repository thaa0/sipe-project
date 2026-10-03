package com.demo.sipe.qretiquetas.application.port.in;

import java.util.UUID;

public interface GerarQrCodeUseCase {

    /**
     * PNG do QR de um extintor. O conteúdo é apenas o UUID, sem URL (RNF01).
     *
     * @throws com.demo.sipe.extintores.domain.exception.ExtintorNaoEncontradoException se o extintor não existe
     */
    byte[] gerarPng(UUID idExtintor);
}
