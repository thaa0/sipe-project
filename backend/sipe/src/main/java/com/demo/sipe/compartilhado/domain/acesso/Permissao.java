package com.demo.sipe.compartilhado.domain.acesso;

import java.util.EnumSet;
import java.util.Set;

/**
 * Matriz de permissões por perfil (Fonte da Verdade §2). Único ponto de configuração do controle de acesso.
 * Perfis são independentes: um perfil só tem a permissão se estiver listado nela (sem herança).
 * Cada tarefa que criar endpoints de negócio aplica a permissão correspondente com {@link RequerPermissao}.
 */
public enum Permissao {

    // Admin
    CONFIGURAR_INSTANCIA(Perfil.ADMIN), // intervalo de inspeção e antecedência do alerta
    GERENCIAR_REGRAS_VENCIMENTO(Perfil.ADMIN),
    ENVIAR_PLANTA_BAIXA(Perfil.ADMIN),
    GERENCIAR_GESTORES(Perfil.ADMIN), // cadastrar, listar, ativar e desativar

    // Admin e Gestor
    CONSULTAR_REGRAS_VENCIMENTO(Perfil.ADMIN, Perfil.GESTOR),
    CONSULTAR_PLANTA_BAIXA(Perfil.ADMIN, Perfil.GESTOR, Perfil.INSPETOR), // Inspetor: marcar ponto (SIPE-31)
    GERENCIAR_CHECKLIST(Perfil.ADMIN, Perfil.GESTOR),

    // Gestor
    GERENCIAR_INSPETORES(Perfil.GESTOR), // cadastrar, listar, ativar e desativar
    GERENCIAR_EXTINTORES(Perfil.GESTOR),
    POSICIONAR_EXTINTOR_PLANTA(Perfil.GESTOR),
    GERAR_ETIQUETAS(Perfil.GESTOR),

    // Todos (o Inspetor só os itens ativos, que formam o formulário de inspeção)
    CONSULTAR_CHECKLIST(Perfil.ADMIN, Perfil.GESTOR, Perfil.INSPETOR),

    // Gestor e Inspetor
    ABRIR_OCORRENCIA(Perfil.GESTOR, Perfil.INSPETOR),
    CONSULTAR_INSPECOES(Perfil.GESTOR, Perfil.INSPETOR), // histórico, somente leitura
    CONSULTAR_EXTINTOR(Perfil.GESTOR, Perfil.INSPETOR), // resumo e marcadores da planta, somente leitura (SIPE-31)

    // Inspetor (inclui sincronização offline e registro de recarga/teste hidrostático)
    REGISTRAR_INSPECAO(Perfil.INSPETOR),
    MARCAR_PONTO_EXTINTOR_SEM_POSICAO(Perfil.INSPETOR); // só extintor ainda sem posição (SIPE-31)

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
