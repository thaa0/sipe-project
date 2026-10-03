package com.demo.sipe.notificacao.domain.model;

import java.util.List;

/**
 * E-mail para o Admin confirmar que o SMTP da instância funciona (SIPE-29).
 */
public final class ModeloEmailTeste {

    private ModeloEmailTeste() {
    }

    public static Email montar(String destinatario, String nome, String enviadoEm) {
        return new Email(List.of(destinatario), "[SIPE] E-mail de teste",
                "Olá, " + nome + ".\n\nEste é um e-mail de teste do SIPE, enviado em " + enviadoEm + ".\n"
                        + "Se você recebeu esta mensagem, o envio de e-mails da instância está funcionando: "
                        + "alertas de vencimento e avisos de ocorrência chegarão aos Gestores.\n"
                        + "\n--\nMensagem automática do SIPE. Não responda a este e-mail.\n",
                List.of());
    }
}
