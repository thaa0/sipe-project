package com.demo.sipe.qretiquetas.adapter.out.zxing;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.demo.sipe.qretiquetas.application.port.out.GeradorQrCodePort;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

/**
 * QR com correção de erro M (resiste a etiquetas um pouco gastas) e margem mínima de 2 módulos.
 */
@Component
class ZxingGeradorQrCodeAdapter implements GeradorQrCodePort {

    private static final Map<EncodeHintType, Object> OPCOES = Map.of(
            EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M,
            EncodeHintType.MARGIN, 2,
            EncodeHintType.CHARACTER_SET, "UTF-8");

    @Override
    public byte[] gerarPng(String conteudo, int ladoPixels) {
        try {
            BitMatrix matriz = new QRCodeWriter().encode(conteudo, BarcodeFormat.QR_CODE, ladoPixels, ladoPixels, OPCOES);
            ByteArrayOutputStream saida = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matriz, "PNG", saida);
            return saida.toByteArray();
        } catch (WriterException e) {
            throw new IllegalStateException("Falha ao gerar o QR code.", e);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
