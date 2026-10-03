package com.demo.sipe.qretiquetas.application.service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.compartilhado.domain.exception.RegraNegocioException;
import com.demo.sipe.qretiquetas.application.port.in.GerarEtiquetasUseCase;
import com.demo.sipe.qretiquetas.application.port.out.ExtintoresParaEtiquetaPort;
import com.demo.sipe.qretiquetas.application.port.out.GeradorPdfEtiquetasPort;
import com.demo.sipe.qretiquetas.application.port.out.GeradorQrCodePort;
import com.demo.sipe.qretiquetas.domain.model.Etiqueta;

public class GerarEtiquetasService implements GerarEtiquetasUseCase {

    /** Resolução do QR dentro do PDF (pixels): nítido na impressão sem pesar o arquivo. */
    static final int LADO_QR_PIXELS = 300;
    private static final String CAMPO = "ids";

    private final ExtintoresParaEtiquetaPort extintores;
    private final GeradorQrCodePort geradorQr;
    private final GeradorPdfEtiquetasPort geradorPdf;
    private final int maximoPorPdf;

    public GerarEtiquetasService(ExtintoresParaEtiquetaPort extintores, GeradorQrCodePort geradorQr,
            GeradorPdfEtiquetasPort geradorPdf, int maximoPorPdf) {
        this.extintores = extintores;
        this.geradorQr = geradorQr;
        this.geradorPdf = geradorPdf;
        this.maximoPorPdf = maximoPorPdf;
    }

    @Override
    public byte[] gerarPdf(List<UUID> idsExtintores) {
        if (idsExtintores == null || idsExtintores.isEmpty()) {
            throw selecaoInvalida(List.of(new DetalheErro(CAMPO, "Selecione ao menos um extintor.")));
        }
        List<UUID> ids = List.copyOf(new LinkedHashSet<>(idsExtintores));
        if (ids.size() > maximoPorPdf) {
            throw selecaoInvalida(List.of(new DetalheErro(CAMPO,
                    "Selecione no máximo " + maximoPorPdf + " extintores por vez.")));
        }
        Map<UUID, String> codigos = extintores.codigos(ids);
        List<DetalheErro> inexistentes = ids.stream().filter(id -> !codigos.containsKey(id))
                .map(id -> new DetalheErro(CAMPO, "Extintor não encontrado: " + id)).toList();
        if (!inexistentes.isEmpty()) {
            throw selecaoInvalida(inexistentes);
        }
        return geradorPdf.gerar(ids.stream()
                .map(id -> new Etiqueta(codigos.get(id), geradorQr.gerarPng(id.toString(), LADO_QR_PIXELS)))
                .toList());
    }

    private static RegraNegocioException selecaoInvalida(List<DetalheErro> detalhes) {
        return new RegraNegocioException("SELECAO_INVALIDA", detalhes.get(0).mensagem(), detalhes);
    }
}
