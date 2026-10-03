package com.demo.sipe.inspecoes.adapter.in.web;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.demo.sipe.compartilhado.domain.acesso.Permissao;
import com.demo.sipe.compartilhado.domain.acesso.RequerPermissao;
import com.demo.sipe.compartilhado.domain.paginacao.Paginacao;
import com.demo.sipe.inspecoes.application.port.in.ConsultarInspecoesUseCase;
import com.demo.sipe.inspecoes.domain.model.HistoricoInspecoes;

/**
 * Histórico de inspeções de um extintor (SIPE-22), da mais recente para a mais antiga.
 */
@RestController
@RequerPermissao(Permissao.CONSULTAR_INSPECOES)
class HistoricoInspecoesController {

    record Inspetor(String nome) {
    }

    record ResumoResposta(UUID idInspecao, OffsetDateTime dataInspecao, Inspetor inspetor, String statusGeral) {
    }

    record Extintor(UUID idExtintor, String codExtintor) {
    }

    record PaginaResposta(Extintor extintor, List<ResumoResposta> itens, int pagina, int tamanho, long total,
            int totalPaginas) {

        static PaginaResposta de(HistoricoInspecoes historico) {
            var pagina = historico.inspecoes();
            return new PaginaResposta(new Extintor(historico.idExtintor(), historico.codExtintor()), pagina.itens().stream()
                    .map(r -> new ResumoResposta(r.idInspecao(), r.dataInspecao(), new Inspetor(r.nomeInspetor()),
                            r.statusGeral().getCodigo()))
                    .toList(), pagina.numero(), pagina.tamanho(), pagina.total(), pagina.totalPaginas());
        }
    }

    private final ConsultarInspecoesUseCase consultarInspecoes;

    HistoricoInspecoesController(ConsultarInspecoesUseCase consultarInspecoes) {
        this.consultarInspecoes = consultarInspecoes;
    }

    @GetMapping("/api/v1/extintores/{idExtintor}/inspecoes")
    PaginaResposta listar(@PathVariable UUID idExtintor, @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "" + Paginacao.TAMANHO_PADRAO) int size) {
        return PaginaResposta.de(consultarInspecoes.listarDoExtintor(idExtintor, new Paginacao(page, size)));
    }
}
