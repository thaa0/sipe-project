package com.demo.sipe.configuracao.application.port.in;

import java.util.List;

import com.demo.sipe.configuracao.domain.model.RegraVencimento;

public interface ConsultarRegrasVencimentoUseCase {

    /** As regras dos três tipos, na ordem pó químico, água, CO2. */
    List<RegraVencimento> listar();
}
