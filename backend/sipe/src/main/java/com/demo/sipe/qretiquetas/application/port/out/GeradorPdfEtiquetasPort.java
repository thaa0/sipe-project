package com.demo.sipe.qretiquetas.application.port.out;

import java.util.List;

import com.demo.sipe.qretiquetas.domain.model.Etiqueta;

public interface GeradorPdfEtiquetasPort {

    /** PDF A4 com as etiquetas em grade, quebrando páginas quando preciso. */
    byte[] gerar(List<Etiqueta> etiquetas);
}
