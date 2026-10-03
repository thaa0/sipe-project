package com.demo.sipe.inspecoes.application.port.in;

import java.util.UUID;

import com.demo.sipe.inspecoes.domain.model.DadosBrutosInspecao;
import com.demo.sipe.inspecoes.domain.model.Inspecao;

/**
 * Registra uma inspeção online (SIPE-21) e atualiza o extintor, tudo na mesma transação.
 * Extintor inexistente ou desativado → ExtintorNaoEncontradoException (404); dados, checklist ou foto inválidos → 422.
 */
public interface RegistrarInspecaoUseCase {

    /**
     * @param idInspetor quem registra (vem do token, nunca do corpo)
     * @param foto       conteúdo da foto anexa; nulo ou vazio quando não há foto
     */
    Inspecao registrar(UUID idInspetor, DadosBrutosInspecao dados, byte[] foto);
}
