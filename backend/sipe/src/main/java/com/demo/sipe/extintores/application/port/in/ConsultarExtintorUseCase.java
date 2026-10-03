package com.demo.sipe.extintores.application.port.in;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.demo.sipe.extintores.domain.model.Extintor;

public interface ConsultarExtintorUseCase {

    Optional<ExtintorDetalhado> buscarPorId(UUID idExtintor);

    /** Os extintores encontrados entre os ids informados (ids inexistentes são ignorados). */
    List<Extintor> buscarPorIds(Collection<UUID> ids);
}
