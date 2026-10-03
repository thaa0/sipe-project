package com.demo.sipe.configuracao.adapter.in.web;

import static com.demo.sipe.compartilhado.adapter.in.web.CamposJson.inteiroObrigatorio;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.demo.sipe.compartilhado.domain.acesso.Permissao;
import com.demo.sipe.compartilhado.domain.acesso.RequerPermissao;
import com.demo.sipe.configuracao.application.port.in.AtualizarRegraVencimentoUseCase;
import com.demo.sipe.configuracao.application.port.in.AtualizarRegraVencimentoUseCase.AtualizarRegraComando;
import com.demo.sipe.configuracao.application.port.in.ConsultarRegrasVencimentoUseCase;
import com.demo.sipe.configuracao.domain.exception.RegraVencimentoInvalidaException;
import com.demo.sipe.configuracao.domain.exception.TipoAgenteNaoEncontradoException;
import com.demo.sipe.configuracao.domain.model.TipoAgente;

import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api/v1/regras-vencimento")
class RegrasVencimentoController {

    private final ConsultarRegrasVencimentoUseCase consultarRegras;
    private final AtualizarRegraVencimentoUseCase atualizarRegra;

    RegrasVencimentoController(ConsultarRegrasVencimentoUseCase consultarRegras,
            AtualizarRegraVencimentoUseCase atualizarRegra) {
        this.consultarRegras = consultarRegras;
        this.atualizarRegra = atualizarRegra;
    }

    @GetMapping
    @RequerPermissao(Permissao.CONSULTAR_REGRAS_VENCIMENTO)
    List<RegraVencimentoResposta> listar() {
        return consultarRegras.listar().stream().map(RegraVencimentoResposta::de).toList();
    }

    @PutMapping("/{tipoAgente}")
    @RequerPermissao(Permissao.GERENCIAR_REGRAS_VENCIMENTO)
    RegraVencimentoResposta atualizar(@PathVariable String tipoAgente, @RequestBody JsonNode corpo) {
        TipoAgente tipo = TipoAgente.deCodigo(tipoAgente).orElseThrow(TipoAgenteNaoEncontradoException::new);
        int recarga = inteiroObrigatorio(corpo, "prazo_recarga_meses", RegraVencimentoInvalidaException::doCampo);
        int teste = inteiroObrigatorio(corpo, "prazo_teste_hidrostatico_meses",
                RegraVencimentoInvalidaException::doCampo);
        return RegraVencimentoResposta.de(atualizarRegra.atualizar(new AtualizarRegraComando(tipo, recarga, teste)));
    }
}
