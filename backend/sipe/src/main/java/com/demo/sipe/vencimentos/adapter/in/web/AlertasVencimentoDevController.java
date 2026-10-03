package com.demo.sipe.vencimentos.adapter.in.web;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import com.demo.sipe.compartilhado.domain.acesso.Permissao;
import com.demo.sipe.compartilhado.domain.acesso.RequerPermissao;
import com.demo.sipe.vencimentos.application.port.in.ExecutarAlertasVencimentoUseCase;

/**
 * Gatilho manual da rotina diária, só no perfil dev (testes e demonstração). Não existe em produção.
 */
@Profile("dev")
@RestController
@RequerPermissao(Permissao.CONFIGURAR_INSTANCIA)
class AlertasVencimentoDevController {

    private final ExecutarAlertasVencimentoUseCase executarAlertas;

    AlertasVencimentoDevController(ExecutarAlertasVencimentoUseCase executarAlertas) {
        this.executarAlertas = executarAlertas;
    }

    @PostMapping("/api/v1/dev/alertas-vencimento/executar")
    ExecutarAlertasVencimentoUseCase.Resultado executar() {
        return executarAlertas.executar();
    }
}
