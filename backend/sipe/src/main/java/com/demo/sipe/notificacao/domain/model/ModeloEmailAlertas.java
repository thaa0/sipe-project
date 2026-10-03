package com.demo.sipe.notificacao.domain.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

/**
 * E-mail diário consolidado de vencimentos aos Gestores (SIPE-28): uma seção "a vencer" e outra "vencidos".
 */
public final class ModeloEmailAlertas {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Comparator<ItemAlertaVencimento> ORDEM = Comparator
            .comparing(ItemAlertaVencimento::dataVencimento).thenComparing(ItemAlertaVencimento::codExtintor);

    private ModeloEmailAlertas() {
    }

    public static Email montar(List<ItemAlertaVencimento> aVencer, List<ItemAlertaVencimento> vencidos,
            LocalDate hoje, List<String> destinatarios) {
        String assunto = "[SIPE] Alerta de vencimento: " + quantidade(aVencer.size(), "a vencer", "a vencer") + ", "
                + quantidade(vencidos.size(), "vencido", "vencidos");
        StringBuilder corpo = new StringBuilder("Resumo de vencimentos dos extintores em ")
                .append(hoje.format(DATA)).append(".\n");
        secao(corpo, "A VENCER", aVencer, "vence em");
        secao(corpo, "VENCIDOS", vencidos, "venceu em");
        corpo.append("\nAcesse o SIPE para ver os detalhes de cada extintor.\n")
                .append("\n--\nMensagem automática do SIPE. Não responda a este e-mail.\n");
        return new Email(destinatarios, assunto, corpo.toString(), List.of());
    }

    private static void secao(StringBuilder corpo, String titulo, List<ItemAlertaVencimento> itens, String verbo) {
        if (itens.isEmpty()) {
            return;
        }
        corpo.append('\n').append(titulo).append(" (").append(itens.size()).append(")\n");
        itens.stream().sorted(ORDEM).forEach(item -> corpo.append("- ").append(item.codExtintor()).append(" · ")
                .append(item.localizacao()).append(" — ").append(item.oQueVence()).append(' ').append(verbo)
                .append(' ').append(item.dataVencimento().format(DATA)).append('\n'));
    }

    private static String quantidade(int n, String singular, String plural) {
        return n + " " + (n == 1 ? singular : plural);
    }
}
