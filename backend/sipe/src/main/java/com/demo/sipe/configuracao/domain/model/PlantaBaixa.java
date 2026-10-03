package com.demo.sipe.configuracao.domain.model;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.compartilhado.domain.exception.RegraNegocioException;

/**
 * Planta baixa da instância (uma só). Enviar de novo substitui a anterior.
 */
public final class PlantaBaixa {

    private final byte[] imagem;
    private final String tipoMime;
    private final OffsetDateTime atualizadoEm;

    private PlantaBaixa(byte[] imagem, String tipoMime, OffsetDateTime atualizadoEm) {
        this.imagem = Objects.requireNonNull(imagem);
        this.tipoMime = Objects.requireNonNull(tipoMime);
        this.atualizadoEm = Objects.requireNonNull(atualizadoEm);
    }

    /**
     * Valida formato (PNG ou JPEG, pelo conteúdo) e tamanho máximo.
     */
    public static PlantaBaixa nova(byte[] imagem, long tamanhoMaximoBytes, OffsetDateTime agora) {
        if (imagem == null || imagem.length == 0) {
            throw erro("FORMATO_INVALIDO", "Envie uma imagem PNG ou JPEG.");
        }
        if (imagem.length > tamanhoMaximoBytes) {
            throw erro("ARQUIVO_MUITO_GRANDE",
                    "A imagem tem mais de " + (tamanhoMaximoBytes / (1024 * 1024)) + " MB. Reduza e envie de novo.");
        }
        FormatoImagem formato = FormatoImagem.detectar(imagem)
                .orElseThrow(() -> erro("FORMATO_INVALIDO", "Formato não aceito. Envie uma imagem PNG ou JPEG."));
        return new PlantaBaixa(imagem.clone(), formato.getTipoMime(), agora);
    }

    public static PlantaBaixa reconstituir(byte[] imagem, String tipoMime, OffsetDateTime atualizadoEm) {
        return new PlantaBaixa(imagem, tipoMime, atualizadoEm);
    }

    private static RegraNegocioException erro(String codigo, String mensagem) {
        return new RegraNegocioException(codigo, mensagem, List.of(new DetalheErro("arquivo", mensagem)));
    }

    public byte[] getImagem() {
        return imagem.clone();
    }

    public String getTipoMime() {
        return tipoMime;
    }

    public OffsetDateTime getAtualizadoEm() {
        return atualizadoEm;
    }

    public int tamanhoBytes() {
        return imagem.length;
    }
}
