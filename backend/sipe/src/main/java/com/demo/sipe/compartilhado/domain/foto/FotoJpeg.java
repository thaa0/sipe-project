package com.demo.sipe.compartilhado.domain.foto;

import java.util.Arrays;
import java.util.Optional;

/**
 * Foto anexa de inspeção ou ocorrência (Fonte §3.2): só JPEG, reconhecido pelo conteúdo, de até 1 MB.
 * O app redimensiona (máx. 1280 px) e comprime antes de enviar; o servidor só confere.
 */
public final class FotoJpeg {

    public static final String TIPO_MIME = "image/jpeg";
    public static final int TAMANHO_MAXIMO_BYTES = 1024 * 1024;

    private static final byte[] ASSINATURA = { (byte) 0xFF, (byte) 0xD8, (byte) 0xFF };

    private final byte[] conteudo;

    private FotoJpeg(byte[] conteudo) {
        this.conteudo = conteudo.clone();
    }

    /** Sem arquivo (ausente ou vazio) → vazio; arquivo que não é JPEG ou passa de 1 MB → FotoInvalidaException. */
    public static Optional<FotoJpeg> opcional(byte[] conteudo) {
        if (conteudo == null || conteudo.length == 0) {
            return Optional.empty();
        }
        if (conteudo.length > TAMANHO_MAXIMO_BYTES) {
            throw new FotoInvalidaException("A foto passa de 1 MB. Tire outra foto ou reduza a imagem.");
        }
        if (conteudo.length < ASSINATURA.length
                || !Arrays.equals(conteudo, 0, ASSINATURA.length, ASSINATURA, 0, ASSINATURA.length)) {
            throw new FotoInvalidaException("A foto deve estar no formato JPEG.");
        }
        return Optional.of(new FotoJpeg(conteudo));
    }

    /** Foto já validada, lida do banco. */
    public static FotoJpeg reconstituir(byte[] conteudo) {
        return new FotoJpeg(conteudo);
    }

    public byte[] getConteudo() {
        return conteudo.clone();
    }

    public String getTipoMime() {
        return TIPO_MIME;
    }
}
