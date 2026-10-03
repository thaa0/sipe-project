package com.demo.sipe.inspecoes.application.port.out;

import java.util.Optional;
import java.util.UUID;

import com.demo.sipe.inspecoes.domain.model.ExtintorInspecionavel;

/**
 * Extintores ativos (os desativados não são inspecionáveis e ficam de fora).
 */
public interface ExtintoresInspecaoPort {

    Optional<ExtintorInspecionavel> ativoPorId(UUID idExtintor);

    Optional<ExtintorInspecionavel> ativoPorCodigo(String codExtintor);
}
