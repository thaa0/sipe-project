package com.demo.sipe.inspecoes.adapter.in.web;

import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.demo.sipe.compartilhado.domain.acesso.Permissao;
import com.demo.sipe.compartilhado.domain.acesso.RequerPermissao;
import com.demo.sipe.inspecoes.application.port.in.ConsultarContextoInspecaoUseCase;

/**
 * Abre o formulário de inspeção a partir do QR (UUID) ou do código digitado (SIPE-20).
 */
@RestController
@RequestMapping("/api/v1/inspecao/extintor")
@RequerPermissao(Permissao.REGISTRAR_INSPECAO)
class ContextoInspecaoController {

    private final ConsultarContextoInspecaoUseCase consultarContexto;

    ContextoInspecaoController(ConsultarContextoInspecaoUseCase consultarContexto) {
        this.consultarContexto = consultarContexto;
    }

    @GetMapping("/{idExtintor}")
    ContextoInspecaoResposta porId(@PathVariable UUID idExtintor) {
        return ContextoInspecaoResposta.de(consultarContexto.porId(idExtintor));
    }

    @GetMapping
    ContextoInspecaoResposta porCodigo(@RequestParam("cod") String codExtintor) {
        return ContextoInspecaoResposta.de(consultarContexto.porCodigo(codExtintor));
    }
}
