package com.demo.sipe.extintores.application.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.extintores.application.port.in.ImportarExtintoresUseCase;
import com.demo.sipe.extintores.application.port.out.ExtintorRepositoryPort;
import com.demo.sipe.extintores.application.port.out.LeitorPlanilhaPort;
import com.demo.sipe.extintores.application.port.out.LeitorPlanilhaPort.ArquivoIlegivelException;
import com.demo.sipe.extintores.application.port.out.LeitorPlanilhaPort.Linha;
import com.demo.sipe.extintores.application.port.out.LeitorPlanilhaPort.Planilha;
import com.demo.sipe.extintores.application.port.out.ParametrosVencimentoPort;
import com.demo.sipe.extintores.domain.exception.DadosExtintorInvalidosException;
import com.demo.sipe.extintores.domain.exception.LoteInvalidoException;
import com.demo.sipe.extintores.domain.model.CalculadoraVencimentos;
import com.demo.sipe.extintores.domain.model.DadosExtintor;
import com.demo.sipe.extintores.domain.model.Extintor;
import com.demo.sipe.extintores.domain.model.ModeloPlanilha;
import com.demo.sipe.extintores.domain.model.ParametrosVencimento;
import com.demo.sipe.extintores.domain.model.RegrasCadastroExtintor;

/**
 * Carga em lote (Fonte §3.5): valida o arquivo inteiro e grava tudo numa transação, ou não grava nada.
 */
public class ImportarExtintoresService implements ImportarExtintoresUseCase {

    private static final int LINHA_CABECALHO = 1;
    private static final String COLUNA_COD = "cod_extintor";

    private final LeitorPlanilhaPort leitor;
    private final ExtintorRepositoryPort extintores;
    private final ParametrosVencimentoPort parametros;
    private final Clock relogio;
    private final ZoneId fusoHorario;

    public ImportarExtintoresService(LeitorPlanilhaPort leitor, ExtintorRepositoryPort extintores,
            ParametrosVencimentoPort parametros, Clock relogio, ZoneId fusoHorario) {
        this.leitor = leitor;
        this.extintores = extintores;
        this.parametros = parametros;
        this.relogio = relogio;
        this.fusoHorario = fusoHorario;
    }

    @Override
    public String modelo() {
        return ModeloPlanilha.cabecalho();
    }

    @Override
    @Transactional
    public int importar(byte[] arquivo) {
        Planilha planilha = ler(arquivo);
        validarCabecalho(planilha.cabecalho());
        if (planilha.linhas().isEmpty()) {
            throw erroUnico(new DetalheErro(null, "A planilha não tem extintores (só o cabeçalho).", LINHA_CABECALHO));
        }

        List<DetalheErro> problemas = new ArrayList<>();
        Map<Integer, DadosExtintor> validas = converterLinhas(planilha.linhas(), problemas);
        Map<Integer, String> codigos = codigosInformados(planilha.linhas());
        verificarCodigosRepetidosNoArquivo(codigos, problemas);
        verificarCodigosJaCadastrados(codigos, problemas);
        if (!problemas.isEmpty()) {
            problemas.sort((a, b) -> Integer.compare(a.linha(), b.linha()));
            throw new LoteInvalidoException(problemas);
        }

        ParametrosVencimento vigentes = parametros.vigentes();
        LocalDate hoje = LocalDate.now(relogio.withZone(fusoHorario));
        OffsetDateTime agora = OffsetDateTime.now(relogio);
        List<Extintor> novos = validas.values().stream()
                .map(dados -> Extintor.novo(dados, CalculadoraVencimentos.calcular(dados.referencias(), vigentes), hoje,
                        agora))
                .toList();
        extintores.salvarTodos(novos);
        return novos.size();
    }

    private Planilha ler(byte[] arquivo) {
        try {
            return leitor.ler(arquivo);
        } catch (ArquivoIlegivelException e) {
            throw erroUnico(new DetalheErro(null, e.getMessage(), LINHA_CABECALHO));
        }
    }

    private static void validarCabecalho(List<String> cabecalho) {
        List<String> recebido = cabecalho.stream().map(String::trim).toList();
        if (separadaPorVirgula(recebido)) {
            throw erroUnico(new DetalheErro(null, "A planilha está separada por vírgula (,). Use ponto e vírgula (;) "
                    + "entre as colunas: no LibreOffice, \"Salvar como\" → CSV → \"Delimitador de campo: ;\"; no Excel, "
                    + "\"CSV (separado por ponto e vírgula)\". Ou baixe o modelo de novo.", LINHA_CABECALHO));
        }
        if (!recebido.equals(ModeloPlanilha.COLUNAS)) {
            throw erroUnico(new DetalheErro(null,
                    "Cabeçalho inválido. Use exatamente: " + ModeloPlanilha.cabecalho() + " (baixe o modelo).",
                    LINHA_CABECALHO));
        }
    }

    /** Cabeçalho que só vira o padrão quando dividido por vírgula: arquivo salvo com o separador errado. */
    private static boolean separadaPorVirgula(List<String> cabecalho) {
        return cabecalho.size() == 1
                && List.of(cabecalho.get(0).split(",")).stream().map(String::trim).toList().equals(ModeloPlanilha.COLUNAS);
    }

    /** Converte cada linha com as regras da SIPE-11 (datas DD-MM-AAAA), acumulando os erros com o número da linha. */
    private static Map<Integer, DadosExtintor> converterLinhas(List<Linha> linhas, List<DetalheErro> problemas) {
        Map<Integer, DadosExtintor> validas = new LinkedHashMap<>();
        for (Linha linha : linhas) {
            if (linha.valores().size() != ModeloPlanilha.COLUNAS.size()) {
                problemas.add(new DetalheErro(null, "A linha tem " + linha.valores().size() + " colunas; o modelo tem "
                        + ModeloPlanilha.COLUNAS.size() + ".", linha.numero()));
                continue;
            }
            try {
                validas.put(linha.numero(), RegrasCadastroExtintor.converter(ModeloPlanilha.dadosDa(linha.valores()),
                        RegrasCadastroExtintor.BRASILEIRO));
            } catch (DadosExtintorInvalidosException e) {
                e.getDetalhes().forEach(detalhe -> problemas.add(detalhe.naLinha(linha.numero())));
            }
        }
        return validas;
    }

    /** Código (sem espaços nas pontas) de cada linha que o informou, mesmo que a linha tenha outros erros. */
    private static Map<Integer, String> codigosInformados(List<Linha> linhas) {
        Map<Integer, String> codigos = new LinkedHashMap<>();
        for (Linha linha : linhas) {
            String cod = linha.valores().isEmpty() ? "" : linha.valores().get(0).trim();
            if (!cod.isEmpty()) {
                codigos.put(linha.numero(), cod);
            }
        }
        return codigos;
    }

    private static void verificarCodigosRepetidosNoArquivo(Map<Integer, String> codigos, List<DetalheErro> problemas) {
        Map<String, Integer> primeiraOcorrencia = new HashMap<>();
        codigos.forEach((numero, cod) -> {
            Integer anterior = primeiraOcorrencia.putIfAbsent(cod, numero);
            if (anterior != null) {
                problemas.add(new DetalheErro(COLUNA_COD,
                        "Código repetido no arquivo (já aparece na linha " + anterior + ").", numero));
            }
        });
    }

    private void verificarCodigosJaCadastrados(Map<Integer, String> codigos, List<DetalheErro> problemas) {
        Set<String> existentes = extintores.codigosExistentes(codigos.values().stream().distinct().toList());
        codigos.forEach((numero, cod) -> {
            if (existentes.contains(cod)) {
                problemas.add(new DetalheErro(COLUNA_COD, "Já existe um extintor cadastrado com este código.", numero));
            }
        });
    }

    private static LoteInvalidoException erroUnico(DetalheErro detalhe) {
        return new LoteInvalidoException(List.of(detalhe));
    }
}
