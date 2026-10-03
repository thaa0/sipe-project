package com.demo.sipe.extintores.application.port.out;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import com.demo.sipe.compartilhado.domain.paginacao.Pagina;
import com.demo.sipe.compartilhado.domain.paginacao.Paginacao;
import com.demo.sipe.extintores.domain.model.Extintor;
import com.demo.sipe.extintores.domain.model.FiltroExtintores;

public interface ExtintorRepositoryPort {

    boolean existePorCodigo(String codExtintor);

    /** Se o código já é usado por outro extintor que não o informado. */
    boolean existePorCodigoEmOutro(String codExtintor, UUID idExtintor);

    /** Dos códigos informados, os que já estão cadastrados. */
    Set<String> codigosExistentes(Collection<String> codigos);

    Optional<Extintor> buscarPorId(UUID idExtintor);

    Optional<Extintor> buscarPorCodigo(String codExtintor);

    List<Extintor> buscarPorIds(Collection<UUID> ids);

    List<Extintor> listarAtivosPosicionados();

    /** Todos os ativos, em ordem de código (rotina diária de vencimentos). */
    List<Extintor> listarAtivos();

    /** Em ordem crescente de código. */
    Pagina<Extintor> listar(FiltroExtintores filtro, Paginacao paginacao);

    /**
     * @throws com.demo.sipe.extintores.domain.exception.CodExtintorDuplicadoException se o código já estiver em uso
     */
    Extintor salvar(Extintor extintor);

    /**
     * @throws com.demo.sipe.extintores.domain.exception.CodExtintorDuplicadoException se algum código já existir
     */
    void salvarTodos(List<Extintor> extintores);
}
