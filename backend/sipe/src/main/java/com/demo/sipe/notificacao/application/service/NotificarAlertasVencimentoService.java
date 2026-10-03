package com.demo.sipe.notificacao.application.service;

import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.demo.sipe.notificacao.application.port.in.NotificarAlertasVencimentoUseCase;
import com.demo.sipe.notificacao.application.port.out.EnvioEmailPort;
import com.demo.sipe.notificacao.application.port.out.UsuariosNotificacaoPort;
import com.demo.sipe.notificacao.domain.model.ItemAlertaVencimento;
import com.demo.sipe.notificacao.domain.model.ModeloEmailAlertas;

public class NotificarAlertasVencimentoService implements NotificarAlertasVencimentoUseCase {

    private static final Logger log = LoggerFactory.getLogger(NotificarAlertasVencimentoService.class);

    private final UsuariosNotificacaoPort usuarios;
    private final EnvioEmailPort envio;

    public NotificarAlertasVencimentoService(UsuariosNotificacaoPort usuarios, EnvioEmailPort envio) {
        this.usuarios = usuarios;
        this.envio = envio;
    }

    @Override
    public boolean notificar(List<ItemAlertaVencimento> aVencer, List<ItemAlertaVencimento> vencidos,
            LocalDate hoje) {
        if (aVencer.isEmpty() && vencidos.isEmpty()) {
            return false;
        }
        List<String> gestores = usuarios.emailsGestoresAtivos();
        if (gestores.isEmpty()) {
            log.warn("Alertas de vencimento não enviados: não há Gestor ativo. Nova tentativa na próxima execução.");
            return false;
        }
        envio.enviar(ModeloEmailAlertas.montar(aVencer, vencidos, hoje, gestores));
        return true;
    }
}
