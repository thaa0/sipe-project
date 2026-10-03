package com.demo.sipe.extintores.adapter.in.web;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.demo.sipe.compartilhado.adapter.in.web.CamposJson;
import com.demo.sipe.compartilhado.domain.acesso.Permissao;
import com.demo.sipe.compartilhado.domain.acesso.RequerPermissao;
import com.demo.sipe.extintores.application.port.in.MarcarPrimeiraPosicaoUseCase;
import com.demo.sipe.extintores.domain.exception.PosicaoInvalidaException;
import com.demo.sipe.extintores.domain.model.Extintor;

import tools.jackson.databind.JsonNode;

/**
 * Inspetor marca o ponto de um extintor ainda sem posição, a partir da inspeção (SIPE-31).
 */
@RestController
@RequerPermissao(Permissao.MARCAR_PONTO_EXTINTOR_SEM_POSICAO)
class PrimeiraPosicaoController {

    record PosicaoResposta(UUID idExtintor, BigDecimal posicaoX, BigDecimal posicaoY) {
    }

    private final MarcarPrimeiraPosicaoUseCase marcarPrimeiraPosicao;

    PrimeiraPosicaoController(MarcarPrimeiraPosicaoUseCase marcarPrimeiraPosicao) {
        this.marcarPrimeiraPosicao = marcarPrimeiraPosicao;
    }

    @PutMapping("/api/v1/inspecao/extintor/{idExtintor}/posicao")
    PosicaoResposta marcar(@PathVariable UUID idExtintor, @RequestBody JsonNode corpo) {
        BigDecimal x = CamposJson.decimalObrigatorio(corpo, "posicao_x", PosicaoInvalidaException::doCampo);
        BigDecimal y = CamposJson.decimalObrigatorio(corpo, "posicao_y", PosicaoInvalidaException::doCampo);
        Extintor extintor = marcarPrimeiraPosicao.marcar(idExtintor, x, y);
        return new PosicaoResposta(extintor.getId(), extintor.getPosicaoX(), extintor.getPosicaoY());
    }
}
