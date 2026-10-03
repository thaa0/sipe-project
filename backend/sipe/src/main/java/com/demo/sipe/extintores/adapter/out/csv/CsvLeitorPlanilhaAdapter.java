package com.demo.sipe.extintores.adapter.out.csv;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.demo.sipe.extintores.application.port.out.LeitorPlanilhaPort;

/**
 * CSV em UTF-8 (com ou sem BOM), separador ';', campos opcionalmente entre aspas (aspas internas dobradas).
 * Aceita quebras de linha LF ou CRLF.
 */
@Component
class CsvLeitorPlanilhaAdapter implements LeitorPlanilhaPort {

    private static final char SEPARADOR = ';';
    private static final char ASPAS = '"';
    private static final char BOM = '﻿';

    @Override
    public Planilha ler(byte[] arquivo) {
        String texto = decodificar(arquivo);
        if (!texto.isEmpty() && texto.charAt(0) == BOM) {
            texto = texto.substring(1);
        }
        String[] linhasDoArquivo = texto.split("\r?\n", -1);
        if (texto.isBlank()) {
            throw new ArquivoIlegivelException("Arquivo vazio. Use o modelo com o cabeçalho na primeira linha.");
        }
        List<String> cabecalho = campos(linhasDoArquivo[0]);
        List<Linha> linhas = new ArrayList<>();
        for (int i = 1; i < linhasDoArquivo.length; i++) {
            String conteudo = linhasDoArquivo[i];
            if (!conteudo.isBlank()) {
                linhas.add(new Linha(i + 1, campos(conteudo)));
            }
        }
        return new Planilha(cabecalho, linhas);
    }

    private static String decodificar(byte[] arquivo) {
        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(arquivo))
                    .toString();
        } catch (CharacterCodingException e) {
            throw new ArquivoIlegivelException(
                    "O arquivo não está em UTF-8. No Excel, use \"Salvar como\" → \"CSV UTF-8 (separado por vírgulas)\".");
        }
    }

    /** Divide uma linha nos campos, respeitando aspas. */
    static List<String> campos(String linha) {
        List<String> campos = new ArrayList<>();
        StringBuilder atual = new StringBuilder();
        boolean entreAspas = false;
        for (int i = 0; i < linha.length(); i++) {
            char c = linha.charAt(i);
            if (entreAspas) {
                if (c == ASPAS && i + 1 < linha.length() && linha.charAt(i + 1) == ASPAS) {
                    atual.append(ASPAS);
                    i++;
                } else if (c == ASPAS) {
                    entreAspas = false;
                } else {
                    atual.append(c);
                }
            } else if (c == ASPAS) {
                entreAspas = true;
            } else if (c == SEPARADOR) {
                campos.add(atual.toString());
                atual.setLength(0);
            } else {
                atual.append(c);
            }
        }
        campos.add(atual.toString());
        return campos;
    }
}
