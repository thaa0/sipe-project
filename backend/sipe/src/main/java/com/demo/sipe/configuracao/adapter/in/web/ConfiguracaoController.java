package com.demo.sipe.configuracao.adapter.in.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.demo.sipe.compartilhado.domain.acesso.Permissao;
import com.demo.sipe.compartilhado.domain.acesso.RequerPermissao;
import com.demo.sipe.configuracao.application.port.in.AtualizarFrequenciaInspecaoUseCase;
import com.demo.sipe.configuracao.application.port.in.ConsultarConfiguracaoUseCase;

@RestController
@RequestMapping("/api/v1/configuracao")
@RequerPermissao(Permissao.CONFIGURAR_INSTANCIA)
class ConfiguracaoController {

    private final ConsultarConfiguracaoUseCase consultarConfiguracao;
    private final AtualizarFrequenciaInspecaoUseCase atualizarFrequenciaInspecao;

    ConfiguracaoController(ConsultarConfiguracaoUseCase consultarConfiguracao,
            AtualizarFrequenciaInspecaoUseCase atualizarFrequenciaInspecao) {
        this.consultarConfiguracao = consultarConfiguracao;
        this.atualizarFrequenciaInspecao = atualizarFrequenciaInspecao;
    }

    @GetMapping
    ConfiguracaoResposta consultar() {
        return ConfiguracaoResposta.de(consultarConfiguracao.consultar());
    }

    @PatchMapping
    ConfiguracaoResposta atualizar(@RequestBody AtualizarConfiguracaoRequisicao requisicao) {
        return ConfiguracaoResposta.de(atualizarFrequenciaInspecao.atualizar(requisicao.frequenciaInspecaoDias()));
    }
}
