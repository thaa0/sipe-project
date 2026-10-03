package com.demo.sipe.qretiquetas.application.port.out;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;

public interface ExtintoresParaEtiquetaPort {

    /** Código do campus de cada extintor encontrado (ids inexistentes ficam de fora). */
    Map<UUID, String> codigos(Collection<UUID> idsExtintores);
}
