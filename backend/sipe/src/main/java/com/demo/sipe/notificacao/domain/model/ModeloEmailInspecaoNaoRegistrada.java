package com.demo.sipe.notificacao.domain.model;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * E-mail de inspeção não sincronizada (SIPE-25, Fonte §3.4.1). Assunto exato da Fonte.
 */
public final class ModeloEmailInspecaoNaoRegistrada {

    public static final String NOME_ANEXO = "foto-inspecao.jpg";

    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private ModeloEmailInspecaoNaoRegistrada() {
    }

    public static Email montar(InspecaoNaoRegistrada inspecao, String inspetorNome, String inspetorEmail,
            ZoneId fusoCampus, List<String> destinatarios) {
        String assunto = "[SIPE] Inspeção não registrada: extintor não encontrado ou desativado ("
                + inspecao.codigoInformado() + ")";
        StringBuilder corpo = new StringBuilder()
                .append("Uma inspeção feita sem internet não pôde ser registrada no SIPE.\n\n")
                .append("Motivo: extintor ").append(inspecao.motivo()).append('\n')
                .append("Código informado: ").append(inspecao.codigoInformado()).append(" (")
                .append(inspecao.origem()).append(")\n")
                .append("Inspetor: ").append(inspetorNome).append(" (").append(inspetorEmail).append(")\n")
                .append("Data/hora da inspeção (aparelho): ").append(horaDoAparelho(inspecao.dataInspecao()))
                .append('\n')
                .append("Recebida pelo sistema em: ")
                .append(inspecao.recebidaEm().atZoneSameInstant(fusoCampus).format(DATA_HORA)).append('\n')
                .append("Status geral: ").append(inspecao.statusGeral()).append('\n')
                .append("Observação geral: ").append(textoOuTraco(inspecao.observacaoGeral())).append('\n');
        if (inspecao.recargaRealizadaEm() != null) {
            corpo.append("Recarga realizada em: ").append(data(inspecao.recargaRealizadaEm())).append('\n');
        }
        if (inspecao.testeHidrostaticoRealizadoEm() != null) {
            corpo.append("Teste hidrostático realizado em: ").append(data(inspecao.testeHidrostaticoRealizadoEm()))
                    .append('\n');
        }
        corpo.append("\nItens do checklist:\n");
        for (InspecaoNaoRegistrada.Item item : inspecao.itens()) {
            corpo.append("- ").append(item.descricao()).append(": ").append(item.status());
            if (item.observacao() != null) {
                corpo.append(" — ").append(item.observacao());
            }
            corpo.append('\n');
        }
        if (inspecao.foto() != null) {
            corpo.append("\nA foto enviada está anexa.\n");
        }
        corpo.append("\nConfira o cadastro do extintor e, se for o caso, registre a inspeção novamente.\n")
                .append("\n--\nMensagem automática do SIPE. Não responda a este e-mail.\n");
        List<Email.Anexo> anexos = inspecao.foto() == null ? List.of()
                : List.of(new Email.Anexo(NOME_ANEXO, "image/jpeg", inspecao.foto()));
        return new Email(destinatarios, assunto, corpo.toString(), anexos);
    }

    private static String horaDoAparelho(OffsetDateTime data) {
        return data.format(DATA_HORA) + " (UTC" + data.getOffset().getId().replace("Z", "+00:00") + ")";
    }

    private static String data(LocalDate data) {
        return data.format(DATA);
    }

    private static String textoOuTraco(String texto) {
        return texto == null || texto.isBlank() ? "—" : texto;
    }
}
