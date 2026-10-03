package com.demo.sipe.extintores.adapter.out.persistence;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.demo.sipe.extintores.domain.model.FiltroExtintores;

import jakarta.persistence.criteria.Predicate;

/**
 * Traduz o filtro de domínio para critérios JPA.
 */
final class ExtintorEspecificacoes {

    private static final char ESCAPE = '\\';

    private ExtintorEspecificacoes() {
    }

    static Specification<ExtintorJpaEntity> de(FiltroExtintores filtro) {
        return (raiz, consulta, cb) -> {
            List<Predicate> condicoes = new ArrayList<>();
            if (filtro.ativo() != null) {
                condicoes.add(cb.equal(raiz.get("ativo"), filtro.ativo()));
            }
            if (filtro.situacao() != null) {
                condicoes.add(cb.equal(raiz.get("situacao"), filtro.situacao().getCodigo()));
            }
            if (filtro.tipoAgente() != null) {
                condicoes.add(cb.equal(raiz.get("tipoAgente"), filtro.tipoAgente().getCodigo()));
            }
            if (filtro.busca() != null) {
                String padrao = "%" + escaparCuringas(filtro.busca().toLowerCase()) + "%";
                condicoes.add(cb.or(
                        cb.like(cb.lower(raiz.get("codExtintor")), padrao, ESCAPE),
                        cb.like(cb.lower(raiz.get("localizacao")), padrao, ESCAPE)));
            }
            return cb.and(condicoes.toArray(Predicate[]::new));
        };
    }

    /** O que a pessoa digita é texto: % e _ não viram curingas. */
    private static String escaparCuringas(String texto) {
        return texto.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
