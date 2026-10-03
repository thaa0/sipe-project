package com.demo.sipe.compartilhado.adapter.in.web.erro;

import org.springframework.http.HttpStatus;

import com.demo.sipe.compartilhado.domain.exception.AcessoNegadoException;
import com.demo.sipe.compartilhado.domain.exception.ConflitoException;
import com.demo.sipe.compartilhado.domain.exception.DominioException;
import com.demo.sipe.compartilhado.domain.exception.NaoAutenticadoException;
import com.demo.sipe.compartilhado.domain.exception.RecursoNaoEncontradoException;
import com.demo.sipe.compartilhado.domain.exception.RegraNegocioException;
import com.demo.sipe.compartilhado.domain.exception.ServicoIndisponivelException;

/**
 * Traduz o tipo da exceção de domínio para o status HTTP da convenção da API.
 */
public final class StatusHttpDeExcecao {

    private StatusHttpDeExcecao() {
    }

    public static HttpStatus de(DominioException excecao) {
        if (excecao instanceof NaoAutenticadoException) {
            return HttpStatus.UNAUTHORIZED;
        }
        if (excecao instanceof AcessoNegadoException) {
            return HttpStatus.FORBIDDEN;
        }
        if (excecao instanceof RecursoNaoEncontradoException) {
            return HttpStatus.NOT_FOUND;
        }
        if (excecao instanceof ConflitoException) {
            return HttpStatus.CONFLICT;
        }
        if (excecao instanceof RegraNegocioException) {
            return HttpStatus.UNPROCESSABLE_CONTENT;
        }
        if (excecao instanceof ServicoIndisponivelException) {
            return HttpStatus.SERVICE_UNAVAILABLE;
        }
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }
}
