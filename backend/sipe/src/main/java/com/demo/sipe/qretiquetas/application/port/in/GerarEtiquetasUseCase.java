package com.demo.sipe.qretiquetas.application.port.in;

import java.util.List;
import java.util.UUID;

public interface GerarEtiquetasUseCase {

    /**
     * PDF com uma etiqueta (QR + código) por extintor, na ordem pedida; ids repetidos geram uma etiqueta só.
     *
     * @throws com.demo.sipe.compartilhado.domain.exception.RegraNegocioException 422 SELECAO_INVALIDA se a lista
     *         estiver vazia, passar do limite ou tiver ids inexistentes (nenhum PDF é gerado)
     */
    byte[] gerarPdf(List<UUID> idsExtintores);
}
