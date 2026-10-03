package com.demo.sipe.configuracao.domain.exception;

import com.demo.sipe.compartilhado.domain.exception.RecursoNaoEncontradoException;

public class TipoAgenteNaoEncontradoException extends RecursoNaoEncontradoException {

    public TipoAgenteNaoEncontradoException() {
        super("TIPO_AGENTE_NAO_ENCONTRADO", "Tipo de agente desconhecido. Use po_quimico, agua ou co2.");
    }
}
