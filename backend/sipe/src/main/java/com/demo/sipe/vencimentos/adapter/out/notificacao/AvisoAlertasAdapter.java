package com.demo.sipe.vencimentos.adapter.out.notificacao;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Component;

import com.demo.sipe.notificacao.application.port.in.NotificarAlertasVencimentoUseCase;
import com.demo.sipe.notificacao.domain.exception.EnvioEmailException;
import com.demo.sipe.notificacao.domain.model.ItemAlertaVencimento;
import com.demo.sipe.vencimentos.application.exception.FalhaAvisoException;
import com.demo.sipe.vencimentos.application.port.out.AvisoAlertasPort;
import com.demo.sipe.vencimentos.domain.model.AlertaPendente;

@Component
class AvisoAlertasAdapter implements AvisoAlertasPort {

    private final NotificarAlertasVencimentoUseCase notificarAlertas;

    AvisoAlertasAdapter(NotificarAlertasVencimentoUseCase notificarAlertas) {
        this.notificarAlertas = notificarAlertas;
    }

    @Override
    public boolean avisar(List<AlertaPendente> aVencer, List<AlertaPendente> vencidos, LocalDate hoje) {
        try {
            return notificarAlertas.notificar(itens(aVencer), itens(vencidos), hoje);
        } catch (EnvioEmailException e) {
            throw new FalhaAvisoException(e.getMessage(), e);
        }
    }

    private static List<ItemAlertaVencimento> itens(List<AlertaPendente> alertas) {
        return alertas.stream().map(a -> new ItemAlertaVencimento(a.extintor().codExtintor(),
                a.extintor().localizacao(), a.tipo().getNome(), a.dataVencimento())).toList();
    }
}
