package com.demo.sipe.qretiquetas.adapter.in.web;

import java.time.Duration;
import java.util.UUID;

import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.demo.sipe.compartilhado.domain.acesso.Permissao;
import com.demo.sipe.compartilhado.domain.acesso.RequerPermissao;
import com.demo.sipe.qretiquetas.application.port.in.GerarQrCodeUseCase;

@RestController
@RequerPermissao(Permissao.GERAR_ETIQUETAS)
class QrCodeController {

    private final GerarQrCodeUseCase gerarQrCode;

    QrCodeController(GerarQrCodeUseCase gerarQrCode) {
        this.gerarQrCode = gerarQrCode;
    }

    /** O conteúdo do QR nunca muda (é o UUID), então o navegador pode guardar a imagem. */
    @GetMapping(path = "/api/v1/extintores/{idExtintor}/qrcode", produces = MediaType.IMAGE_PNG_VALUE)
    ResponseEntity<byte[]> qrcode(@PathVariable UUID idExtintor) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(Duration.ofDays(30)).cachePrivate())
                .contentType(MediaType.IMAGE_PNG)
                .body(gerarQrCode.gerarPng(idExtintor));
    }
}
