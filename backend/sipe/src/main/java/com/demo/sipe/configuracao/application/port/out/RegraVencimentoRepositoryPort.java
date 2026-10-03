package com.demo.sipe.configuracao.application.port.out;

import java.util.List;
import java.util.Optional;

import com.demo.sipe.configuracao.domain.model.RegraVencimento;
import com.demo.sipe.configuracao.domain.model.TipoAgente;

public interface RegraVencimentoRepositoryPort {

    List<RegraVencimento> listar();

    Optional<RegraVencimento> buscarPorTipo(TipoAgente tipoAgente);

    RegraVencimento salvar(RegraVencimento regra);
}
