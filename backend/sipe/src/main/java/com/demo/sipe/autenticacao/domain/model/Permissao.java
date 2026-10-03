package com.demo.sipe.autenticacao.domain.model;

import java.util.EnumSet;
import java.util.Set;

import com.demo.sipe.usuarios.domain.model.Perfil;

/**
 * Matriz de permissões por perfil (Fonte da Verdade §2). Único ponto de configuração do controle de acesso.
 * Perfis são independentes: um perfil só tem a permissão se estiver listado nela (sem herança).
 * Cada tarefa que criar endpoints de negócio aplica a permissão correspondente com {@link RequerPermissao}.
 */
public enum Permissao {

    // Admin
    CONFIGURAR_INSTANCIA(Perfil.ADMIN),
    GERENCIAR_REGRAS_VENCIMENTO(Perfil.ADMIN),
    CONFIGURAR_ANTECEDENCIA_ALERTA(Perfil.ADMIN),
    ENVIAR_PLANTA_BAIXA(Perfil.ADMIN),
    CADASTRAR_GESTOR(Perfil.ADMIN),

    // Admin e Gestor
    GERENCIAR_CHECKLIST(Perfil.ADMIN, Perfil.GESTOR),

    // Gestor
    CADASTRAR_INSPETOR(Perfil.GESTOR),
    GERENCIAR_EXTINTORES(Perfil.GESTOR),
    POSICIONAR_EXTINTOR_PLANTA(Perfil.GESTOR),
    GERAR_ETIQUETAS(Perfil.GESTOR),

    // Gestor e Inspetor
    ABRIR_OCORRENCIA(Perfil.GESTOR, Perfil.INSPETOR),

    // Inspetor (inclui sincronização offline e registro de recarga/teste hidrostático)
    REGISTRAR_INSPECAO(Perfil.INSPETOR);

    private final Set<Perfil> perfis;

    Permissao(Perfil primeiro, Perfil... demais) {
        this.perfis = EnumSet.of(primeiro, demais);
    }

    public boolean permite(Perfil perfil) {
        return perfil != null && perfis.contains(perfil);
    }

    public Set<Perfil> getPerfis() {
        return EnumSet.copyOf(perfis);
    }
}
