package com.demo.sipe.inspecoes.application.port.out;

import java.util.Optional;
import java.util.UUID;

import com.demo.sipe.inspecoes.domain.model.EfeitosNoExtintor;
import com.demo.sipe.inspecoes.domain.model.ExtintorInspecionavel;
import com.demo.sipe.inspecoes.domain.model.OrigemIdentificador;

/**
 * Extintores ativos (os desativados não são inspecionáveis e ficam de fora).
 */
public interface ExtintoresInspecaoPort {

    /** Extintor achado na sincronização, ativo ou não. */
    record ExtintorCadastrado(UUID id, boolean ativo) {
    }

    Optional<ExtintorInspecionavel> ativoPorId(UUID idExtintor);

    Optional<ExtintorInspecionavel> ativoPorCodigo(String codExtintor);

    /** Código do extintor, ativo ou desativado (o histórico continua após a desativação). */
    Optional<String> codigoDe(UUID idExtintor);

    /**
     * Pelo UUID lido no QR ou pelo código digitado (sem espaços nas pontas). Vazio se não existir; UUID malformado
     * também conta como inexistente.
     */
    Optional<ExtintorCadastrado> localizar(OrigemIdentificador origem, String identificador);

    /**
     * Leva a inspeção ao extintor: datas de inspeção, recarga e teste (só avançam) e situação recalculada.
     * Recarga e teste podem ser nulos (não informados).
     */
    void aplicarInspecao(UUID idExtintor, EfeitosNoExtintor efeitos);
}
