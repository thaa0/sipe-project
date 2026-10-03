package com.demo.sipe.notificacao.domain.model;

import java.util.List;

/**
 * E-mail imediato de ocorrência aos Gestores (SIPE-27, Fonte §3.3).
 */
public final class ModeloEmailOcorrencia {

    public static final String NOME_ANEXO = "foto-ocorrencia.jpg";

    private ModeloEmailOcorrencia() {
    }

    public static Email montar(AvisoOcorrencia aviso, List<String> destinatarios) {
        String assunto = "[SIPE] Ocorrência: " + aviso.tipo() + " (" + aviso.codExtintor() + ")";
        StringBuilder corpo = new StringBuilder()
                .append("Uma ocorrência foi registrada no SIPE.\n\n")
                .append("Tipo: ").append(aviso.tipo()).append('\n')
                .append("Extintor: ").append(aviso.codExtintor()).append('\n')
                .append("Localização: ").append(aviso.localizacao()).append('\n')
                .append("Aberta por: ").append(aviso.autorNome()).append(" (").append(aviso.autorEmail())
                .append(")\n")
                .append("Data e hora: ").append(aviso.dataHora()).append('\n');
        if (aviso.efeito() != null) {
            corpo.append("Situação do extintor: ").append(aviso.efeito()).append('\n');
        }
        corpo.append("\nDescrição:\n").append(aviso.descricao()).append('\n');
        if (aviso.foto() != null) {
            corpo.append("\nA foto enviada está anexa.\n");
        }
        corpo.append("\n--\nMensagem automática do SIPE. Não responda a este e-mail.\n");
        List<Email.Anexo> anexos = aviso.foto() == null ? List.of()
                : List.of(new Email.Anexo(NOME_ANEXO, "image/jpeg", aviso.foto()));
        return new Email(destinatarios, assunto, corpo.toString(), anexos);
    }
}
