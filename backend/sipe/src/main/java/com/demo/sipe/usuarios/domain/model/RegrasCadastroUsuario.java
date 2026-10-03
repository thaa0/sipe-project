package com.demo.sipe.usuarios.domain.model;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;

/**
 * Validações dos dados de um novo usuário. Devolve todos os problemas de uma vez.
 */
public final class RegrasCadastroUsuario {

    public static final int TAMANHO_MAXIMO_NOME = 150;
    public static final int TAMANHO_MAXIMO_EMAIL = 255;
    /** Limite do BCrypt: bytes além de 72 seriam ignorados no hash. */
    public static final int TAMANHO_MAXIMO_SENHA_BYTES = 72;

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final int tamanhoMinimoSenha;

    public RegrasCadastroUsuario(int tamanhoMinimoSenha) {
        this.tamanhoMinimoSenha = tamanhoMinimoSenha;
    }

    public List<DetalheErro> validar(String nome, String email, String senha) {
        List<DetalheErro> problemas = new ArrayList<>();
        if (nome == null || nome.isBlank()) {
            problemas.add(new DetalheErro("nome", "O nome é obrigatório."));
        } else if (nome.trim().length() > TAMANHO_MAXIMO_NOME) {
            problemas.add(new DetalheErro("nome", "O nome deve ter no máximo " + TAMANHO_MAXIMO_NOME + " caracteres."));
        }
        String emailNormalizado = Usuario.normalizarEmail(email);
        if (emailNormalizado == null || !EMAIL.matcher(emailNormalizado).matches()
                || emailNormalizado.length() > TAMANHO_MAXIMO_EMAIL) {
            problemas.add(new DetalheErro("email", "Informe um e-mail válido."));
        }
        if (senha == null || senha.length() < tamanhoMinimoSenha) {
            problemas.add(new DetalheErro("senha",
                    "A senha deve ter pelo menos " + tamanhoMinimoSenha + " caracteres."));
        } else if (senha.getBytes(StandardCharsets.UTF_8).length > TAMANHO_MAXIMO_SENHA_BYTES) {
            problemas.add(new DetalheErro("senha", "A senha é longa demais."));
        }
        return problemas;
    }
}
