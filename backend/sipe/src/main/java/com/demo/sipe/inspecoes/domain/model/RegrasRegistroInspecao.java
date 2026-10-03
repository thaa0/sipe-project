package com.demo.sipe.inspecoes.domain.model;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.inspecoes.domain.exception.DadosInspecaoInvalidosException;

/**
 * Valida o formato dos dados da inspeção, devolvendo todos os problemas de uma vez. A conferência das respostas
 * com o checklist ativo fica em {@link Inspecao#registrar}.
 */
public final class RegrasRegistroInspecao {

    public static final int TAMANHO_MAXIMO_OBSERVACAO = 2000;

    private static final DateTimeFormatter DATA_ISO = DateTimeFormatter.ofPattern("uuuu-MM-dd")
            .withResolverStyle(ResolverStyle.STRICT);

    private RegrasRegistroInspecao() {
    }

    public static DadosInspecao converter(DadosBrutosInspecao brutos) {
        List<DetalheErro> problemas = new ArrayList<>();
        UUID extintorId = uuid(brutos.extintorId(), "extintor_id", problemas);
        OffsetDateTime dataInspecao = instante(brutos.dataInspecao(), problemas);
        String observacaoGeral = observacao(brutos.observacaoGeral(), "observacao_geral", problemas);
        LocalDate recarga = data(brutos.recargaRealizadaEm(), "recarga_realizada_em", problemas);
        LocalDate teste = data(brutos.testeHidrostaticoRealizadoEm(), "teste_hidrostatico_realizado_em", problemas);
        List<RespostaItem> respostas = respostas(brutos.itens(), "itens", problemas);
        if (!problemas.isEmpty()) {
            throw new DadosInspecaoInvalidosException(problemas);
        }
        return new DadosInspecao(extintorId, dataInspecao, observacaoGeral, recarga, teste, respostas);
    }

    /**
     * Inspeção feita offline e enviada na sincronização (SIPE-24): o extintor vem como identificador (UUID do QR ou
     * código digitado) e as respostas, em {@code respostas}. Exige ao menos uma resposta.
     */
    public static DadosSincronizacao converterSincronizacao(DadosBrutosSincronizacao brutos) {
        List<DetalheErro> problemas = new ArrayList<>();
        OrigemIdentificador origem = origem(brutos.origemIdentificador(), problemas);
        String identificador = identificador(brutos.identificadorExtintor(), problemas);
        OffsetDateTime dataInspecao = instante(brutos.dataInspecao(), problemas);
        String observacaoGeral = observacao(brutos.observacaoGeral(), "observacao_geral", problemas);
        LocalDate recarga = data(brutos.recargaRealizadaEm(), "recarga_realizada_em", problemas);
        LocalDate teste = data(brutos.testeHidrostaticoRealizadoEm(), "teste_hidrostatico_realizado_em", problemas);
        List<RespostaItem> respostas = respostas(brutos.respostas(), "respostas", problemas);
        if (brutos.respostas() != null && brutos.respostas().isEmpty()) {
            problemas.add(new DetalheErro("respostas", "Envie ao menos uma resposta do checklist."));
        }
        if (!problemas.isEmpty()) {
            throw new DadosInspecaoInvalidosException(problemas);
        }
        return new DadosSincronizacao(identificador, origem, dataInspecao, observacaoGeral, recarga, teste,
                respostas);
    }

    private static OrigemIdentificador origem(String valor, List<DetalheErro> problemas) {
        if (vazio(valor)) {
            problemas.add(new DetalheErro("origem_identificador", "Campo obrigatório."));
            return null;
        }
        return OrigemIdentificador.deCodigo(valor.trim()).orElseGet(() -> {
            problemas.add(new DetalheErro("origem_identificador", "Use qr_id ou cod_manual."));
            return null;
        });
    }

    private static String identificador(String valor, List<DetalheErro> problemas) {
        if (vazio(valor)) {
            problemas.add(new DetalheErro("identificador_extintor", "Campo obrigatório."));
            return null;
        }
        return valor.trim();
    }

    private static List<RespostaItem> respostas(List<DadosBrutosInspecao.RespostaBruta> itens, String campo,
            List<DetalheErro> problemas) {
        if (itens == null) {
            problemas.add(new DetalheErro(campo, "Campo obrigatório."));
            return List.of();
        }
        List<RespostaItem> respostas = new ArrayList<>();
        Set<UUID> vistos = new HashSet<>();
        for (int i = 0; i < itens.size(); i++) {
            String prefixo = campo + "[" + i + "].";
            DadosBrutosInspecao.RespostaBruta bruta = itens.get(i);
            if (bruta == null) {
                problemas.add(new DetalheErro(campo + "[" + i + "]", "Resposta vazia."));
                continue;
            }
            UUID idItem = uuid(bruta.itemChecklistId(), prefixo + "item_checklist_id", problemas);
            StatusItem status = status(bruta.status(), prefixo + "status", problemas);
            String observacao = observacao(bruta.observacao(), prefixo + "observacao", problemas);
            if (idItem != null && !vistos.add(idItem)) {
                problemas.add(new DetalheErro(prefixo + "item_checklist_id", "Item respondido mais de uma vez."));
            } else if (idItem != null && status != null) {
                respostas.add(new RespostaItem(idItem, status, observacao));
            }
        }
        return respostas;
    }

    private static UUID uuid(String valor, String campo, List<DetalheErro> problemas) {
        if (vazio(valor)) {
            problemas.add(new DetalheErro(campo, "Campo obrigatório."));
            return null;
        }
        try {
            return UUID.fromString(valor.trim());
        } catch (IllegalArgumentException e) {
            problemas.add(new DetalheErro(campo, "Identificador inválido."));
            return null;
        }
    }

    private static OffsetDateTime instante(String valor, List<DetalheErro> problemas) {
        if (vazio(valor)) {
            problemas.add(new DetalheErro("data_inspecao", "Campo obrigatório."));
            return null;
        }
        try {
            return OffsetDateTime.parse(valor.trim());
        } catch (DateTimeParseException e) {
            problemas.add(new DetalheErro("data_inspecao",
                    "Data e hora inválidas. Use ISO-8601 com fuso (ex.: 2026-10-03T14:30:00-03:00)."));
            return null;
        }
    }

    private static LocalDate data(String valor, String campo, List<DetalheErro> problemas) {
        if (vazio(valor)) {
            return null;
        }
        try {
            return LocalDate.parse(valor.trim(), DATA_ISO);
        } catch (DateTimeParseException e) {
            problemas.add(new DetalheErro(campo, "Data inválida. Use o formato AAAA-MM-DD (ex.: 2026-10-03)."));
            return null;
        }
    }

    private static StatusItem status(String valor, String campo, List<DetalheErro> problemas) {
        if (vazio(valor)) {
            problemas.add(new DetalheErro(campo, "Campo obrigatório."));
            return null;
        }
        return StatusItem.deCodigo(valor.trim()).orElseGet(() -> {
            problemas.add(new DetalheErro(campo, "Use conforme, nao_conforme ou nao_aplicavel."));
            return null;
        });
    }

    private static String observacao(String valor, String campo, List<DetalheErro> problemas) {
        if (vazio(valor)) {
            return null;
        }
        String normalizada = valor.trim();
        if (normalizada.length() > TAMANHO_MAXIMO_OBSERVACAO) {
            problemas.add(new DetalheErro(campo, "Use no máximo " + TAMANHO_MAXIMO_OBSERVACAO + " caracteres."));
        }
        return normalizada;
    }

    private static boolean vazio(String valor) {
        return valor == null || valor.isBlank();
    }
}
