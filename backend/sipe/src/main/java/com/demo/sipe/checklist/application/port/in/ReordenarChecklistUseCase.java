package com.demo.sipe.checklist.application.port.in;

import java.util.List;
import java.util.UUID;

public interface ReordenarChecklistUseCase {

    /** Recebe todos os itens ativos na nova ordem. */
    void reordenar(List<UUID> idsAtivosEmOrdem);
}
