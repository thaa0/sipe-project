package com.demo.sipe.notificacao.domain.model;

/**
 * Tudo o que o e-mail de ocorrência mostra, já em texto para pessoas. {@code efeito} é nulo quando o tipo não
 * altera o extintor; {@code foto} é nula quando não há anexo.
 */
public record AvisoOcorrencia(String tipo, String codExtintor, String localizacao, String autorNome,
        String autorEmail, String dataHora, String efeito, String descricao, byte[] foto) {
}
