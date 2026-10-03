package com.demo.sipe.notificacao.adapter.in.web;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import com.demo.sipe.compartilhado.domain.acesso.Permissao;
import com.demo.sipe.compartilhado.domain.acesso.RequerPermissao;
import com.demo.sipe.compartilhado.domain.acesso.UsuarioAutenticado;
import com.demo.sipe.notificacao.application.port.in.EnviarEmailTesteUseCase;

/**
 * "Enviar e-mail de teste" das Configurações (SIPE-29): confirma o SMTP institucional sem usar a linha de comando.
 */
@RestController
@RequerPermissao(Permissao.CONFIGURAR_INSTANCIA)
class EmailTesteController {

    record EmailTesteResposta(String enviadoPara) {
    }

    private final EnviarEmailTesteUseCase enviarEmailTeste;

    EmailTesteController(EnviarEmailTesteUseCase enviarEmailTeste) {
        this.enviarEmailTeste = enviarEmailTeste;
    }

    @PostMapping("/api/v1/configuracao/email-teste")
    EmailTesteResposta enviar(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return new EmailTesteResposta(enviarEmailTeste.enviar(usuario.idUsuario()));
    }
}
