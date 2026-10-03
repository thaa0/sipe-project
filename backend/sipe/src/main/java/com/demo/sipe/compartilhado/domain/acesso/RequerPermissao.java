package com.demo.sipe.compartilhado.domain.acesso;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Declara a permissão exigida por um endpoint (no método ou na classe; o método prevalece).
 * Anotação pura, sem framework: a verificação é feita pelo adaptador de segurança do módulo autenticacao.
 * Sem usuário autenticado a resposta é 401; com perfil sem a permissão, 403.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.TYPE, ElementType.METHOD })
public @interface RequerPermissao {

    Permissao value();
}
