package com.demo.sipe.inspecoes.application.port.in;

import java.util.UUID;

import com.demo.sipe.inspecoes.domain.model.DadosBrutosSincronizacao;
import com.demo.sipe.inspecoes.domain.model.ResultadoSincronizacao;

/**
 * Recebe uma inspeção feita offline (SIPE-24). Localiza o extintor pelo UUID do QR ou pelo código digitado:
 * ativo → grava (id gerado no servidor) com os mesmos efeitos da SIPE-21; inexistente ou desativado → não grava e
 * avisa os Gestores por e-mail (SIPE-25). Sem chave de idempotência: reenvio duplica (risco aceito, Fonte §3.4).
 */
public interface SincronizarInspecaoUseCase {

    /**
     * @throws com.demo.sipe.inspecoes.domain.exception.DadosInspecaoInvalidosException 422
     * @throws com.demo.sipe.inspecoes.domain.exception.ItemDesconhecidoException        422
     * @throws com.demo.sipe.compartilhado.domain.foto.FotoInvalidaException              422
     * @throws com.demo.sipe.compartilhado.domain.exception.ServicoIndisponivelException  503 (e-mail falhou)
     */
    ResultadoSincronizacao sincronizar(UUID idInspetor, DadosBrutosSincronizacao dados, byte[] foto);
}
