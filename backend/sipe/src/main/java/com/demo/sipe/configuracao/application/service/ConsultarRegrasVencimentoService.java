package com.demo.sipe.configuracao.application.service;

import java.util.Comparator;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.configuracao.application.port.in.ConsultarRegrasVencimentoUseCase;
import com.demo.sipe.configuracao.application.port.out.RegraVencimentoRepositoryPort;
import com.demo.sipe.configuracao.domain.model.RegraVencimento;

public class ConsultarRegrasVencimentoService implements ConsultarRegrasVencimentoUseCase {

    private final RegraVencimentoRepositoryPort regras;

    public ConsultarRegrasVencimentoService(RegraVencimentoRepositoryPort regras) {
        this.regras = regras;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegraVencimento> listar() {
        return regras.listar().stream().sorted(Comparator.comparing(RegraVencimento::getTipoAgente)).toList();
    }
}
