package com.demo.sipe.usuarios.adapter.out.persistence;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.demo.sipe.usuarios.domain.model.Usuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuario")
class UsuarioJpaEntity {

    @Id
    @Column(name = "id_usuario")
    private UUID id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "senha_hash", nullable = false)
    private String senhaHash;

    @Column(nullable = false)
    private Perfil perfil;

    @Column(nullable = false)
    private boolean ativo;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    protected UsuarioJpaEntity() {
    }

    static UsuarioJpaEntity de(Usuario usuario) {
        UsuarioJpaEntity entidade = new UsuarioJpaEntity();
        entidade.id = usuario.getId();
        entidade.nome = usuario.getNome();
        entidade.email = usuario.getEmail();
        entidade.senhaHash = usuario.getSenhaHash();
        entidade.perfil = usuario.getPerfil();
        entidade.ativo = usuario.isAtivo();
        entidade.criadoEm = usuario.getCriadoEm();
        return entidade;
    }

    Usuario paraDominio() {
        return Usuario.reconstituir(id, nome, email, senhaHash, perfil, ativo, criadoEm);
    }
}
