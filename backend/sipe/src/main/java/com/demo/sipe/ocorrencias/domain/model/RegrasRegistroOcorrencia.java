package com.demo.sipe.ocorrencias.domain.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.ocorrencias.domain.exception.DadosOcorrenciaInvalidosException;

/**
 * Valida os dados da ocorrência, devolvendo todos os problemas de uma vez.
 */
public final class RegrasRegistroOcorrencia {

    public static final int TAMANHO_MAXIMO_DESCRICAO = 2000;

    private RegrasRegistroOcorrencia() {
    }

    public static DadosOcorrencia converter(DadosBrutosOcorrencia brutos) {
        List<DetalheErro> problemas = new ArrayList<>();
        UUID extintorId = extintor(brutos.extintorId(), problemas);
        TipoOcorrencia tipo = tipo(brutos.tipo(), problemas);
        String descricao = descricao(brutos.descricao(), problemas);
        if (!problemas.isEmpty()) {
            throw new DadosOcorrenciaInvalidosException(problemas);
        }
        return new DadosOcorrencia(extintorId, tipo, descricao);
    }

    private static UUID extintor(String valor, List<DetalheErro> problemas) {
        if (vazio(valor)) {
            problemas.add(new DetalheErro("extintor_id", "Campo obrigatório."));
            return null;
        }
        try {
            return UUID.fromString(valor.trim());
        } catch (IllegalArgumentException e) {
            problemas.add(new DetalheErro("extintor_id", "Identificador inválido."));
            return null;
        }
    }

    private static TipoOcorrencia tipo(String valor, List<DetalheErro> problemas) {
        if (vazio(valor)) {
            problemas.add(new DetalheErro("tipo", "Campo obrigatório."));
            return null;
        }
        return TipoOcorrencia.deCodigo(valor.trim()).orElseGet(() -> {
            problemas.add(new DetalheErro("tipo", "Use uso_emergencial, dano, extravio_furto ou outro."));
            return null;
        });
    }

    private static String descricao(String valor, List<DetalheErro> problemas) {
        if (vazio(valor)) {
            problemas.add(new DetalheErro("descricao", "Descreva o que aconteceu."));
            return null;
        }
        String normalizada = valor.trim();
        if (normalizada.length() > TAMANHO_MAXIMO_DESCRICAO) {
            problemas.add(new DetalheErro("descricao", "Use no máximo " + TAMANHO_MAXIMO_DESCRICAO + " caracteres."));
        }
        return normalizada;
    }

    private static boolean vazio(String valor) {
        return valor == null || valor.isBlank();
    }
}
