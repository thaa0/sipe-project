package com.demo.sipe.notificacao.application.port.in;

import java.time.LocalDate;
import java.util.List;

import com.demo.sipe.notificacao.domain.model.ItemAlertaVencimento;

/**
 * Envia um único e-mail com os alertas do dia a todos os Gestores ativos (SIPE-28).
 */
public interface NotificarAlertasVencimentoUseCase {

    /**
     * @return true se o e-mail foi aceito pelo SMTP; false se não havia o que enviar ou nenhum Gestor ativo
     * @throws com.demo.sipe.notificacao.domain.exception.EnvioEmailException se o SMTP falhar
     */
    boolean notificar(List<ItemAlertaVencimento> aVencer, List<ItemAlertaVencimento> vencidos, LocalDate hoje);
}
