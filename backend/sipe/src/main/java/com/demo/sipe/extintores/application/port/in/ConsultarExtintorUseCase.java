package com.demo.sipe.extintores.application.port.in;

import java.util.Optional;
import java.util.UUID;

public interface ConsultarExtintorUseCase {

    Optional<ExtintorDetalhado> buscarPorId(UUID idExtintor);
}
