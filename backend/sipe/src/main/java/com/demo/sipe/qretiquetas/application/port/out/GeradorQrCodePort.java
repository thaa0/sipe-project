package com.demo.sipe.qretiquetas.application.port.out;

public interface GeradorQrCodePort {

    /** Imagem PNG quadrada, com o lado em pixels, contendo exatamente o texto informado. */
    byte[] gerarPng(String conteudo, int ladoPixels);
}
