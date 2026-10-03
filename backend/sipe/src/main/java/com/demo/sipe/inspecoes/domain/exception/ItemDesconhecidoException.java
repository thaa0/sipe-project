package com.demo.sipe.inspecoes.domain.exception;

import java.util.List;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.compartilhado.domain.exception.RegraNegocioException;

/**
 * Resposta para um item que não existe no checklist (nem desativado). Itens nunca são apagados, então isso indica
 * dado corrompido no aparelho.
 */
public class ItemDesconhecidoException extends RegraNegocioException {

    public ItemDesconhecidoException(List<DetalheErro> detalhes) {
        super("ITEM_DESCONHECIDO", "A inspeção tem respostas para itens que não existem no checklist.", detalhes);
    }
}
