package com.demo.sipe.extintores.domain.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.configuracao.domain.model.TipoAgente;
import com.demo.sipe.extintores.domain.exception.DadosExtintorInvalidosException;

/**
 * Valida e converte os campos de um extintor, devolvendo todos os problemas de uma vez. O formato das datas varia
 * com a origem (ISO no formulário, DD-MM-AAAA na planilha da SIPE-12). Datas futuras não são rejeitadas (spec).
 */
public final class RegrasCadastroExtintor {

    public static final int TAMANHO_MAXIMO_COD = 50;
    public static final int TAMANHO_MAXIMO_CAPACIDADE = 30;
    public static final int TAMANHO_MAXIMO_LOCALIZACAO = 200;

    /** AAAA-MM-DD, usado pela API JSON. */
    public static final FormatoData ISO = new FormatoData("uuuu-MM-dd", "AAAA-MM-DD", "2023-02-11");
    /** DD-MM-AAAA, usado pela planilha de carga em lote (Fonte §3.5). */
    public static final FormatoData BRASILEIRO = new FormatoData("dd-MM-uuuu", "DD-MM-AAAA", "11-02-2023");

    public record FormatoData(DateTimeFormatter formatador, String descricao, String exemplo) {

        FormatoData(String padrao, String descricao, String exemplo) {
            this(DateTimeFormatter.ofPattern(padrao).withResolverStyle(ResolverStyle.STRICT), descricao, exemplo);
        }
    }

    private RegrasCadastroExtintor() {
    }

    public static DadosExtintor converter(DadosBrutosExtintor brutos, FormatoData formato) {
        List<DetalheErro> problemas = new ArrayList<>();
        String cod = texto(brutos.codExtintor(), "cod_extintor", TAMANHO_MAXIMO_COD, problemas);
        TipoAgente tipo = tipo(brutos.tipoAgente(), problemas);
        String capacidade = texto(brutos.capacidade(), "capacidade", TAMANHO_MAXIMO_CAPACIDADE, problemas);
        LocalDate fabricacao = data(brutos.dataFabricacao(), "data_fabricacao", true, formato, problemas);
        LocalDate recarga = data(brutos.dataUltimaRecarga(), "data_ultima_recarga", false, formato, problemas);
        LocalDate teste = data(brutos.dataUltimoTesteHidrostatico(), "data_ultimo_teste_hidrostatico", false, formato,
                problemas);
        LocalDate inspecao = data(brutos.dataUltimaInspecao(), "data_ultima_inspecao", true, formato, problemas);
        String localizacao = texto(brutos.localizacao(), "localizacao", TAMANHO_MAXIMO_LOCALIZACAO, problemas);
        if (!problemas.isEmpty()) {
            throw new DadosExtintorInvalidosException(problemas);
        }
        return new DadosExtintor(cod, tipo, capacidade, fabricacao, recarga, teste, inspecao, localizacao);
    }

    private static String texto(String valor, String campo, int maximo, List<DetalheErro> problemas) {
        if (vazio(valor)) {
            problemas.add(new DetalheErro(campo, "Campo obrigatório."));
            return null;
        }
        String normalizado = valor.trim();
        if (normalizado.length() > maximo) {
            problemas.add(new DetalheErro(campo, "Use no máximo " + maximo + " caracteres."));
        }
        return normalizado;
    }

    private static TipoAgente tipo(String valor, List<DetalheErro> problemas) {
        if (vazio(valor)) {
            problemas.add(new DetalheErro("tipo_agente", "Campo obrigatório."));
            return null;
        }
        return TipoAgente.deCodigo(valor.trim()).orElseGet(() -> {
            problemas.add(new DetalheErro("tipo_agente", "Tipo desconhecido. Use po_quimico, agua ou co2."));
            return null;
        });
    }

    private static LocalDate data(String valor, String campo, boolean obrigatoria, FormatoData formato,
            List<DetalheErro> problemas) {
        if (vazio(valor)) {
            if (obrigatoria) {
                problemas.add(new DetalheErro(campo, "Campo obrigatório."));
            }
            return null;
        }
        try {
            return LocalDate.parse(valor.trim(), formato.formatador());
        } catch (DateTimeParseException e) {
            problemas.add(new DetalheErro(campo, "Data inválida (\"" + valor.trim() + "\"). Use o formato "
                    + formato.descricao() + ", com o ano em 4 dígitos (ex.: " + formato.exemplo() + ")."));
            return null;
        }
    }

    private static boolean vazio(String valor) {
        return valor == null || valor.isBlank();
    }
}
