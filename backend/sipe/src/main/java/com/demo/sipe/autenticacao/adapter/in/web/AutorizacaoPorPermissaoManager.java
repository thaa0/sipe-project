package com.demo.sipe.autenticacao.adapter.in.web;

import java.lang.reflect.Method;
import java.util.function.Supplier;

import org.aopalliance.intercept.MethodInvocation;
import org.springframework.aop.support.AopUtils;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.authorization.AuthorizationResult;
import org.springframework.security.core.Authentication;

import com.demo.sipe.autenticacao.application.port.in.AutorizarUseCase;
import com.demo.sipe.compartilhado.domain.acesso.RequerPermissao;
import com.demo.sipe.compartilhado.domain.acesso.UsuarioAutenticado;

/**
 * Aplica {@link RequerPermissao} nas chamadas de método: lê a permissão exigida e consulta o caso de uso de
 * autorização com o usuário do contexto de segurança.
 */
public class AutorizacaoPorPermissaoManager implements AuthorizationManager<MethodInvocation> {

    private final AutorizarUseCase autorizar;

    public AutorizacaoPorPermissaoManager(AutorizarUseCase autorizar) {
        this.autorizar = autorizar;
    }

    @Override
    public AuthorizationResult authorize(Supplier<? extends Authentication> autenticacao, MethodInvocation chamada) {
        RequerPermissao exigida = permissaoExigida(chamada);
        if (exigida == null) {
            return null;
        }
        Authentication atual = autenticacao.get();
        boolean concedido = atual != null && atual.getPrincipal() instanceof UsuarioAutenticado usuario
                && autorizar.permite(usuario, exigida.value());
        return new AuthorizationDecision(concedido);
    }

    private static RequerPermissao permissaoExigida(MethodInvocation chamada) {
        Class<?> alvo = chamada.getThis() == null ? chamada.getMethod().getDeclaringClass()
                : AopUtils.getTargetClass(chamada.getThis());
        Method metodo = AopUtils.getMostSpecificMethod(chamada.getMethod(), alvo);
        RequerPermissao noMetodo = AnnotatedElementUtils.findMergedAnnotation(metodo, RequerPermissao.class);
        return noMetodo != null ? noMetodo : AnnotatedElementUtils.findMergedAnnotation(alvo, RequerPermissao.class);
    }
}
