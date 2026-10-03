package com.demo.sipe.extintores.adapter.out.persistence;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import com.demo.sipe.compartilhado.domain.paginacao.Pagina;
import com.demo.sipe.compartilhado.domain.paginacao.Paginacao;
import com.demo.sipe.extintores.application.port.out.ExtintorRepositoryPort;
import com.demo.sipe.extintores.domain.exception.CodExtintorDuplicadoException;
import com.demo.sipe.extintores.domain.model.Extintor;
import com.demo.sipe.extintores.domain.model.FiltroExtintores;

@Component
class ExtintorPersistenceAdapter implements ExtintorRepositoryPort {

    private static final String RESTRICAO_COD_UNICO = "uq_extintor_cod";

    private final ExtintorJpaRepository jpaRepository;

    ExtintorPersistenceAdapter(ExtintorJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public boolean existePorCodigo(String codExtintor) {
        return jpaRepository.existsByCodExtintor(codExtintor);
    }

    @Override
    public boolean existePorCodigoEmOutro(String codExtintor, UUID idExtintor) {
        return jpaRepository.existsByCodExtintorAndIdNot(codExtintor, idExtintor);
    }

    @Override
    public Set<String> codigosExistentes(Collection<String> codigos) {
        return codigos.isEmpty() ? Set.of() : new HashSet<>(jpaRepository.codigosExistentes(codigos));
    }

    @Override
    public Optional<Extintor> buscarPorId(UUID idExtintor) {
        return jpaRepository.findById(idExtintor).map(ExtintorJpaEntity::paraDominio);
    }

    @Override
    public Optional<Extintor> buscarPorCodigo(String codExtintor) {
        return jpaRepository.findByCodExtintor(codExtintor).map(ExtintorJpaEntity::paraDominio);
    }

    @Override
    public List<Extintor> buscarPorIds(Collection<UUID> ids) {
        return jpaRepository.findAllById(ids).stream().map(ExtintorJpaEntity::paraDominio).toList();
    }

    @Override
    public List<Extintor> listarAtivosPosicionados() {
        return jpaRepository.findByAtivoTrueAndPosicaoXNotNullAndPosicaoYNotNullOrderByCodExtintor().stream()
                .map(ExtintorJpaEntity::paraDominio).toList();
    }

    @Override
    public List<Extintor> listarAtivos() {
        return jpaRepository.findByAtivoTrueOrderByCodExtintor().stream().map(ExtintorJpaEntity::paraDominio).toList();
    }

    @Override
    public Pagina<Extintor> listar(FiltroExtintores filtro, Paginacao paginacao) {
        Page<ExtintorJpaEntity> pagina = jpaRepository.findAll(ExtintorEspecificacoes.de(filtro),
                PageRequest.of(paginacao.numero() - 1, paginacao.tamanho(), Sort.by("codExtintor")));
        return new Pagina<>(pagina.getContent().stream().map(ExtintorJpaEntity::paraDominio).toList(),
                paginacao.numero(), paginacao.tamanho(), pagina.getTotalElements());
    }

    @Override
    public Extintor salvar(Extintor extintor) {
        try {
            return jpaRepository.saveAndFlush(ExtintorJpaEntity.de(extintor)).paraDominio();
        } catch (DataIntegrityViolationException e) {
            throw traduzir(e);
        }
    }

    @Override
    public void salvarTodos(List<Extintor> extintores) {
        try {
            jpaRepository.saveAll(extintores.stream().map(ExtintorJpaEntity::de).toList());
            jpaRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw traduzir(e);
        }
    }

    /** Corrida entre a verificação prévia e a gravação: a restrição única do banco é a garantia final. */
    private static RuntimeException traduzir(DataIntegrityViolationException e) {
        return e.getMostSpecificCause().getMessage().contains(RESTRICAO_COD_UNICO)
                ? new CodExtintorDuplicadoException()
                : e;
    }
}
