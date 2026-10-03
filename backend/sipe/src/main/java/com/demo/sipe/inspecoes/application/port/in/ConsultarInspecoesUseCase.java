package com.demo.sipe.inspecoes.application.port.in;

import java.util.UUID;

import com.demo.sipe.compartilhado.domain.foto.FotoJpeg;
import com.demo.sipe.compartilhado.domain.paginacao.Paginacao;
import com.demo.sipe.inspecoes.domain.model.DetalheInspecao;
import com.demo.sipe.inspecoes.domain.model.HistoricoInspecoes;

/**
 * Histórico de inspeções (SIPE-22), somente leitura. Inclui extintores desativados: o histórico continua.
 */
public interface ConsultarInspecoesUseCase {

    /**
     * Da mais recente para a mais antiga (por data da inspeção no aparelho).
     *
     * @throws com.demo.sipe.extintores.domain.exception.ExtintorNaoEncontradoException se o extintor não existir
     */
    HistoricoInspecoes listarDoExtintor(UUID idExtintor, Paginacao paginacao);

    /** @throws com.demo.sipe.inspecoes.domain.exception.InspecaoNaoEncontradaException */
    DetalheInspecao detalhar(UUID idInspecao);

    /** @throws com.demo.sipe.inspecoes.domain.exception.FotoInspecaoNaoEncontradaException se não houver foto */
    FotoJpeg foto(UUID idInspecao);
}
