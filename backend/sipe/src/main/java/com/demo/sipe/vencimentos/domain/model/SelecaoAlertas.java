package com.demo.sipe.vencimentos.domain.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Decide o que alertar hoje (Fonte §3.1, RF15). Puro: recebe a data de hoje, para ser testável com datas fixas.
 * <ul>
 * <li>antecipado: hoje está entre (vencimento − antecedência) e o vencimento, inclusive;</li>
 * <li>vencido: o vencimento já passou (aviso único);</li>
 * <li>nada é repetido: alerta com a mesma chave já enviado fica de fora.</li>
 * </ul>
 */
public final class SelecaoAlertas {

    private SelecaoAlertas() {
    }

    public static List<AlertaPendente> selecionar(List<ExtintorMonitorado> extintores, LocalDate hoje,
            int diasAntecedencia, Set<ChaveAlerta> jaEnviados) {
        List<AlertaPendente> pendentes = new ArrayList<>();
        for (ExtintorMonitorado extintor : extintores) {
            for (Map.Entry<TipoVencimento, LocalDate> vencimento : extintor.vencimentos().entrySet()) {
                LocalDate data = vencimento.getValue();
                FaseAlerta fase = fase(data, hoje, diasAntecedencia);
                if (fase == null) {
                    continue;
                }
                AlertaPendente alerta = new AlertaPendente(extintor, vencimento.getKey(), fase, data);
                if (!jaEnviados.contains(alerta.chave())) {
                    pendentes.add(alerta);
                }
            }
        }
        return pendentes;
    }

    private static FaseAlerta fase(LocalDate vencimento, LocalDate hoje, int diasAntecedencia) {
        if (hoje.isAfter(vencimento)) {
            return FaseAlerta.VENCIDO;
        }
        return hoje.isBefore(vencimento.minusDays(diasAntecedencia)) ? null : FaseAlerta.ANTECIPADO;
    }
}
