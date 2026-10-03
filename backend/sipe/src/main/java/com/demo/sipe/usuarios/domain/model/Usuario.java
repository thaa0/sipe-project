package com.demo.sipe.usuarios.domain.model;

import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

import com.demo.sipe.compartilhado.domain.acesso.Perfil;

/**
 * Usuário do sistema. A senha só existe aqui como hash.
 */
public final class Usuario {

    private final UUID id;
    private final String nome;
    private final String email;
    private final String senhaHash;
    private final Perfil perfil;
    private final boolean ativo;
    private final OffsetDateTime criadoEm;

    private Usuario(UUID id, String nome, String email, String senhaHash, Perfil perfil, boolean ativo,
            OffsetDateTime criadoEm) {
        this.id = Objects.requireNonNull(id);
        this.nome = Objects.requireNonNull(nome);
        this.email = Objects.requireNonNull(email);
        this.senhaHash = Objects.requireNonNull(senhaHash);
        this.perfil = Objects.requireNonNull(perfil);
        this.ativo = ativo;
        this.criadoEm = Objects.requireNonNull(criadoEm);
    }

    /**
     * Cria um usuário novo, ativo, com e-mail normalizado.
     */
    public static Usuario novo(String nome, String email, String senhaHash, Perfil perfil, OffsetDateTime agora) {
        return new Usuario(UUID.randomUUID(), nome.trim(), normalizarEmail(email), senhaHash, perfil, true, agora);
    }

    /**
     * Recria um usuário já existente (por exemplo, lido do banco), sem aplicar regras de criação.
     */
    public static Usuario reconstituir(UUID id, String nome, String email, String senhaHash, Perfil perfil,
            boolean ativo, OffsetDateTime criadoEm) {
        return new Usuario(id, nome, email, senhaHash, perfil, ativo, criadoEm);
    }

    /**
     * Devolve o usuário com a situação informada (ativo ou não). O usuário nunca é excluído.
     */
    public Usuario comSituacao(boolean ativo) {
        return new Usuario(id, nome, email, senhaHash, perfil, ativo, criadoEm);
    }

    public static String normalizarEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }

    public UUID getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public Perfil getPerfil() {
        return perfil;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public OffsetDateTime getCriadoEm() {
        return criadoEm;
    }
}
