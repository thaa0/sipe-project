package com.demo.sipe.configuracao.domain.model;

import java.util.Arrays;
import java.util.Optional;

/**
 * Formatos de imagem aceitos para a planta, reconhecidos pelo conteúdo (assinatura dos primeiros bytes),
 * não pela extensão do arquivo.
 */
public enum FormatoImagem {

    PNG("image/png", new byte[] { (byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n' }),
    JPEG("image/jpeg", new byte[] { (byte) 0xFF, (byte) 0xD8, (byte) 0xFF });

    private final String tipoMime;
    private final byte[] assinatura;

    FormatoImagem(String tipoMime, byte[] assinatura) {
        this.tipoMime = tipoMime;
        this.assinatura = assinatura;
    }

    public String getTipoMime() {
        return tipoMime;
    }

    public static Optional<FormatoImagem> detectar(byte[] conteudo) {
        return Arrays.stream(values()).filter(formato -> formato.comecaCom(conteudo)).findFirst();
    }

    private boolean comecaCom(byte[] conteudo) {
        return conteudo != null && conteudo.length >= assinatura.length
                && Arrays.equals(conteudo, 0, assinatura.length, assinatura, 0, assinatura.length);
    }
}
