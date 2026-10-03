package com.demo.sipe.ocorrencias.application.port.in;

import java.util.UUID;

import com.demo.sipe.ocorrencias.domain.model.DadosBrutosOcorrencia;
import com.demo.sipe.ocorrencias.domain.model.Ocorrencia;

/**
 * Registra uma ocorrência (SIPE-26) e aplica o efeito no extintor na mesma transação: uso emergencial → pendente de
 * recarga; extravio ou furto → desativado. Extintor inexistente ou desativado → 404; dados ou foto inválidos → 422.
 */
public interface RegistrarOcorrenciaUseCase {

    /**
     * @param idUsuario quem registra (vem do token, nunca do corpo)
     * @param foto      conteúdo da foto anexa; nulo ou vazio quando não há foto
     */
    Ocorrencia registrar(UUID idUsuario, DadosBrutosOcorrencia dados, byte[] foto);
}
