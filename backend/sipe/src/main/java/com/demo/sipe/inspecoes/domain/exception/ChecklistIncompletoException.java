package com.demo.sipe.inspecoes.domain.exception;

import java.util.List;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.compartilhado.domain.exception.RegraNegocioException;

/**
 * Algum item ativo do checklist ficou sem resposta. Os detalhes listam os itens faltantes.
 */
public class ChecklistIncompletoException extends RegraNegocioException {

    public ChecklistIncompletoException(List<DetalheErro> faltantes) {
        super("CHECKLIST_INCOMPLETO", "Responda todos os itens do checklist antes de registrar.", faltantes);
    }
}
