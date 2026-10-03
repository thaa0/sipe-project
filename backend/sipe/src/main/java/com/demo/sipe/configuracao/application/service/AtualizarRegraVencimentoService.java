package com.demo.sipe.configuracao.application.service;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.configuracao.application.port.in.AtualizarRegraVencimentoUseCase;
import com.demo.sipe.configuracao.application.port.out.RegraVencimentoRepositoryPort;
import com.demo.sipe.configuracao.domain.exception.TipoAgenteNaoEncontradoException;
import com.demo.sipe.configuracao.domain.model.RegraVencimento;

public class AtualizarRegraVencimentoService implements AtualizarRegraVencimentoUseCase {

    private final RegraVencimentoRepositoryPort regras;

    public AtualizarRegraVencimentoService(RegraVencimentoRepositoryPort regras) {
        this.regras = regras;
    }

    @Override
    @Transactional
    public RegraVencimento atualizar(AtualizarRegraComando comando) {
        RegraVencimento regra = regras.buscarPorTipo(comando.tipoAgente())
                .orElseThrow(TipoAgenteNaoEncontradoException::new);
        regra.alterarPrazos(comando.prazoRecargaMeses(), comando.prazoTesteHidrostaticoMeses());
        return regras.salvar(regra);
    }
}
