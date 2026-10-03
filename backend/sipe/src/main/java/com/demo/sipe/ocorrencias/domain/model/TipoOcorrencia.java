package com.demo.sipe.ocorrencias.domain.model;

import java.util.Optional;

/**
 * Tipos de ocorrência e o efeito de cada um no extintor (Fonte §3.3).
 */
public enum TipoOcorrencia {

    USO_EMERGENCIAL("uso_emergencial", "Uso emergencial", EfeitoNoExtintor.PENDENTE_RECARGA),
    DANO("dano", "Dano", EfeitoNoExtintor.NENHUM),
    EXTRAVIO_FURTO("extravio_furto", "Extravio ou furto", EfeitoNoExtintor.DESATIVAR),
    OUTRO("outro", "Outro", EfeitoNoExtintor.NENHUM);

    public enum EfeitoNoExtintor {
        NENHUM, PENDENTE_RECARGA, DESATIVAR
    }

    private final String codigo;
    private final String nome;
    private final EfeitoNoExtintor efeito;

    TipoOcorrencia(String codigo, String nome, EfeitoNoExtintor efeito) {
        this.codigo = codigo;
        this.nome = nome;
        this.efeito = efeito;
    }

    public String getCodigo() {
        return codigo;
    }

    /** Nome para pessoas (ex.: assunto do e-mail). */
    public String getNome() {
        return nome;
    }

    public EfeitoNoExtintor getEfeito() {
        return efeito;
    }

    public static Optional<TipoOcorrencia> deCodigo(String codigo) {
        for (TipoOcorrencia tipo : values()) {
            if (tipo.codigo.equals(codigo)) {
                return Optional.of(tipo);
            }
        }
        return Optional.empty();
    }
}
