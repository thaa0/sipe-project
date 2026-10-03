package com.demo.sipe.inspecoes.application.service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.compartilhado.domain.foto.FotoJpeg;
import com.demo.sipe.compartilhado.domain.paginacao.Pagina;
import com.demo.sipe.compartilhado.domain.paginacao.Paginacao;
import com.demo.sipe.extintores.domain.exception.ExtintorNaoEncontradoException;
import com.demo.sipe.inspecoes.application.port.in.ConsultarInspecoesUseCase;
import com.demo.sipe.inspecoes.application.port.out.ChecklistInspecaoPort;
import com.demo.sipe.inspecoes.application.port.out.ExtintoresInspecaoPort;
import com.demo.sipe.inspecoes.application.port.out.InspecaoRepositoryPort;
import com.demo.sipe.inspecoes.application.port.out.UsuariosInspecaoPort;
import com.demo.sipe.inspecoes.domain.exception.FotoInspecaoNaoEncontradaException;
import com.demo.sipe.inspecoes.domain.exception.InspecaoNaoEncontradaException;
import com.demo.sipe.inspecoes.domain.model.DetalheInspecao;
import com.demo.sipe.inspecoes.domain.model.HistoricoInspecoes;
import com.demo.sipe.inspecoes.domain.model.Inspecao;
import com.demo.sipe.inspecoes.domain.model.ItemInspecionado;
import com.demo.sipe.inspecoes.domain.model.ResumoInspecao;

public class ConsultarInspecoesService implements ConsultarInspecoesUseCase {

    /** Usuário apagado não acontece (usuários só são desativados); o texto evita quebrar o histórico. */
    private static final String INSPETOR_DESCONHECIDO = "Usuário removido";

    private final InspecaoRepositoryPort inspecoes;
    private final ExtintoresInspecaoPort extintores;
    private final UsuariosInspecaoPort usuarios;
    private final ChecklistInspecaoPort checklist;

    public ConsultarInspecoesService(InspecaoRepositoryPort inspecoes, ExtintoresInspecaoPort extintores,
            UsuariosInspecaoPort usuarios, ChecklistInspecaoPort checklist) {
        this.inspecoes = inspecoes;
        this.extintores = extintores;
        this.usuarios = usuarios;
        this.checklist = checklist;
    }

    @Override
    @Transactional(readOnly = true)
    public HistoricoInspecoes listarDoExtintor(UUID idExtintor, Paginacao paginacao) {
        String cod = extintores.codigoDe(idExtintor).orElseThrow(ExtintorNaoEncontradoException::new);
        Pagina<ResumoInspecao> pagina = inspecoes.listarDoExtintor(idExtintor, paginacao);
        Map<UUID, String> nomes = usuarios.nomes(pagina.itens().stream().map(ResumoInspecao::inspetorId)
                .distinct().toList());
        return new HistoricoInspecoes(idExtintor, cod,
                pagina.map(r -> r.comNomeInspetor(nomes.getOrDefault(r.inspetorId(), INSPETOR_DESCONHECIDO))));
    }

    @Override
    @Transactional(readOnly = true)
    public DetalheInspecao detalhar(UUID idInspecao) {
        Inspecao inspecao = inspecoes.buscarPorId(idInspecao).orElseThrow(InspecaoNaoEncontradaException::new);
        Map<UUID, Integer> ordem = checklist.ordemDeTodosOsItens();
        Inspecao ordenada = inspecao.comItensOrdenados(Comparator.comparing(
                (ItemInspecionado i) -> ordem.getOrDefault(i.idItemChecklist(), Integer.MAX_VALUE)));
        String nome = usuarios.nomes(List.of(inspecao.getInspetorId()))
                .getOrDefault(inspecao.getInspetorId(), INSPETOR_DESCONHECIDO);
        String cod = extintores.codigoDe(inspecao.getExtintorId()).orElseThrow(ExtintorNaoEncontradoException::new);
        return new DetalheInspecao(ordenada, cod, nome);
    }

    @Override
    @Transactional(readOnly = true)
    public FotoJpeg foto(UUID idInspecao) {
        return inspecoes.fotoDe(idInspecao).orElseThrow(FotoInspecaoNaoEncontradaException::new);
    }
}
