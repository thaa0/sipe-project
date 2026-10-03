package com.demo.sipe.configuracao;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/configuracao")
@PreAuthorize("hasRole('ADMIN')")
public class ConfiguracaoController {

    private final ConfiguracaoService configuracaoService;

    public ConfiguracaoController(ConfiguracaoService configuracaoService) {
        this.configuracaoService = configuracaoService;
    }

    @GetMapping
    public ConfiguracaoResposta obter() {
        return ConfiguracaoResposta.de(configuracaoService.obter());
    }

    @PatchMapping
    public ConfiguracaoResposta atualizar(@RequestBody AtualizarConfiguracaoRequisicao requisicao) {
        return ConfiguracaoResposta.de(
                configuracaoService.atualizarFrequenciaInspecao(requisicao.frequenciaInspecaoDias()));
    }
}
