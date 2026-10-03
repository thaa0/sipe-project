package com.demo.sipe.configuracao.adapter.in.web;

import static com.demo.sipe.compartilhado.adapter.in.web.CamposJson.inteiroOpcional;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.demo.sipe.compartilhado.domain.acesso.Permissao;
import com.demo.sipe.compartilhado.domain.acesso.RequerPermissao;
import com.demo.sipe.configuracao.application.port.in.AtualizarConfiguracaoUseCase;
import com.demo.sipe.configuracao.application.port.in.AtualizarConfiguracaoUseCase.AtualizarConfiguracaoComando;
import com.demo.sipe.configuracao.application.port.in.ConsultarConfiguracaoUseCase;
import com.demo.sipe.configuracao.domain.exception.ConfiguracaoInvalidaException;

import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api/v1/configuracao")
@RequerPermissao(Permissao.CONFIGURAR_INSTANCIA)
class ConfiguracaoController {

    private final ConsultarConfiguracaoUseCase consultarConfiguracao;
    private final AtualizarConfiguracaoUseCase atualizarConfiguracao;

    ConfiguracaoController(ConsultarConfiguracaoUseCase consultarConfiguracao,
            AtualizarConfiguracaoUseCase atualizarConfiguracao) {
        this.consultarConfiguracao = consultarConfiguracao;
        this.atualizarConfiguracao = atualizarConfiguracao;
    }

    @GetMapping
    ConfiguracaoResposta consultar() {
        return ConfiguracaoResposta.de(consultarConfiguracao.consultar());
    }

    /**
     * Atualização parcial: aceita frequencia_inspecao_dias e/ou dias_antecedencia_alerta.
     */
    @PatchMapping
    ConfiguracaoResposta atualizar(@RequestBody JsonNode corpo) {
        Integer frequencia = inteiroOpcional(corpo, "frequencia_inspecao_dias", ConfiguracaoInvalidaException::doCampo)
                .orElse(null);
        Integer antecedencia = inteiroOpcional(corpo, "dias_antecedencia_alerta",
                ConfiguracaoInvalidaException::doCampo).orElse(null);
        return ConfiguracaoResposta.de(
                atualizarConfiguracao.atualizar(new AtualizarConfiguracaoComando(frequencia, antecedencia)));
    }
}
