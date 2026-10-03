package com.demo.sipe.vencimentos.application.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.demo.sipe.vencimentos.application.exception.FalhaAvisoException;
import com.demo.sipe.vencimentos.application.port.in.ExecutarAlertasVencimentoUseCase;
import com.demo.sipe.vencimentos.application.port.out.AlertaVencimentoRepositoryPort;
import com.demo.sipe.vencimentos.application.port.out.AntecedenciaAlertaPort;
import com.demo.sipe.vencimentos.application.port.out.AvisoAlertasPort;
import com.demo.sipe.vencimentos.application.port.out.ExtintoresVencimentoPort;
import com.demo.sipe.vencimentos.domain.model.AlertaPendente;
import com.demo.sipe.vencimentos.domain.model.FaseAlerta;
import com.demo.sipe.vencimentos.domain.model.SelecaoAlertas;

/**
 * Sem transação única: o e-mail fica entre a seleção e o registro. Cada passo usa a transação do seu módulo.
 */
public class ExecutarAlertasVencimentoService implements ExecutarAlertasVencimentoUseCase {

    private static final Logger log = LoggerFactory.getLogger(ExecutarAlertasVencimentoService.class);

    private final ExtintoresVencimentoPort extintores;
    private final AntecedenciaAlertaPort antecedencia;
    private final AlertaVencimentoRepositoryPort alertas;
    private final AvisoAlertasPort aviso;
    private final Clock relogio;
    private final ZoneId fusoHorario;

    public ExecutarAlertasVencimentoService(ExtintoresVencimentoPort extintores, AntecedenciaAlertaPort antecedencia,
            AlertaVencimentoRepositoryPort alertas, AvisoAlertasPort aviso, Clock relogio, ZoneId fusoHorario) {
        this.extintores = extintores;
        this.antecedencia = antecedencia;
        this.alertas = alertas;
        this.aviso = aviso;
        this.relogio = relogio;
        this.fusoHorario = fusoHorario;
    }

    @Override
    public Resultado executar() {
        LocalDate hoje = LocalDate.now(relogio.withZone(fusoHorario));
        int atualizadas = extintores.recalcularSituacoes();
        List<AlertaPendente> pendentes = SelecaoAlertas.selecionar(extintores.ativos(), hoje, antecedencia.dias(),
                alertas.chavesRegistradas());
        List<AlertaPendente> aVencer = pendentes.stream().filter(a -> a.fase() == FaseAlerta.ANTECIPADO).toList();
        List<AlertaPendente> vencidos = pendentes.stream().filter(a -> a.fase() == FaseAlerta.VENCIDO).toList();
        if (pendentes.isEmpty()) {
            log.info("Alertas de vencimento: nada a avisar hoje ({} situação(ões) atualizada(s)).", atualizadas);
            return new Resultado(atualizadas, 0, 0, false);
        }
        boolean enviado;
        try {
            enviado = aviso.avisar(aVencer, vencidos, hoje);
        } catch (FalhaAvisoException e) {
            log.error("Alertas de vencimento não enviados; a próxima execução tenta de novo.", e);
            return new Resultado(atualizadas, aVencer.size(), vencidos.size(), false);
        }
        if (enviado) {
            alertas.registrar(pendentes.stream().map(AlertaPendente::chave).toList(), OffsetDateTime.now(relogio));
            log.info("Alertas de vencimento enviados: {} a vencer, {} vencido(s).", aVencer.size(), vencidos.size());
        }
        return new Resultado(atualizadas, aVencer.size(), vencidos.size(), enviado);
    }
}
