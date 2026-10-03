package com.demo.sipe.extintores.adapter.in.web;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.demo.sipe.compartilhado.domain.acesso.Permissao;
import com.demo.sipe.compartilhado.domain.acesso.RequerPermissao;
import com.demo.sipe.extintores.application.port.in.ListarExtintoresNaPlantaUseCase;
import com.demo.sipe.extintores.domain.model.Extintor;

/**
 * Consulta leve para desenhar os marcadores da planta (SIPE-18; Inspetor desde a SIPE-31). O resumo vem de
 * GET /extintores/{id}.
 */
@RestController
@RequerPermissao(Permissao.CONSULTAR_EXTINTOR)
class PlantaExtintoresController {

    record MarcadorResposta(UUID idExtintor, String codExtintor, BigDecimal posicaoX, BigDecimal posicaoY,
            String situacao) {

        static MarcadorResposta de(Extintor e) {
            return new MarcadorResposta(e.getId(), e.getCodExtintor(), e.getPosicaoX(), e.getPosicaoY(),
                    e.getSituacao().getCodigo());
        }
    }

    private final ListarExtintoresNaPlantaUseCase listarNaPlanta;

    PlantaExtintoresController(ListarExtintoresNaPlantaUseCase listarNaPlanta) {
        this.listarNaPlanta = listarNaPlanta;
    }

    @GetMapping("/api/v1/planta-baixa/extintores")
    List<MarcadorResposta> listar() {
        return listarNaPlanta.listar().stream().map(MarcadorResposta::de).toList();
    }
}
