package com.demo.sipe.notificacao.application.service;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.demo.sipe.notificacao.application.port.in.NotificarOcorrenciaUseCase;
import com.demo.sipe.notificacao.application.port.out.EnvioEmailPort;
import com.demo.sipe.notificacao.application.port.out.ExtintoresNotificacaoPort;
import com.demo.sipe.notificacao.application.port.out.ExtintoresNotificacaoPort.ExtintorResumo;
import com.demo.sipe.notificacao.application.port.out.UsuariosNotificacaoPort;
import com.demo.sipe.notificacao.application.port.out.UsuariosNotificacaoPort.Contato;
import com.demo.sipe.notificacao.domain.exception.EnvioEmailException;
import com.demo.sipe.notificacao.domain.model.AvisoOcorrencia;
import com.demo.sipe.notificacao.domain.model.ModeloEmailOcorrencia;
import com.demo.sipe.ocorrencias.domain.model.OcorrenciaRegistrada;

public class NotificarOcorrenciaService implements NotificarOcorrenciaUseCase {

    private static final Logger log = LoggerFactory.getLogger(NotificarOcorrenciaService.class);
    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");

    private final UsuariosNotificacaoPort usuarios;
    private final ExtintoresNotificacaoPort extintores;
    private final EnvioEmailPort envio;
    private final ZoneId fusoHorario;

    public NotificarOcorrenciaService(UsuariosNotificacaoPort usuarios, ExtintoresNotificacaoPort extintores,
            EnvioEmailPort envio, ZoneId fusoHorario) {
        this.usuarios = usuarios;
        this.extintores = extintores;
        this.envio = envio;
        this.fusoHorario = fusoHorario;
    }

    @Override
    public void notificar(OcorrenciaRegistrada ocorrencia) {
        List<String> gestores = usuarios.emailsGestoresAtivos();
        if (gestores.isEmpty()) {
            log.warn("Ocorrência {} sem aviso por e-mail: não há Gestor ativo.", ocorrencia.idOcorrencia());
            return;
        }
        ExtintorResumo extintor = extintores.resumo(ocorrencia.extintorId())
                .orElse(new ExtintorResumo("(extintor não encontrado)", "-"));
        Contato autor = usuarios.contato(ocorrencia.usuarioId()).orElse(new Contato("(usuário não encontrado)", "-"));
        AvisoOcorrencia aviso = new AvisoOcorrencia(ocorrencia.tipo().getNome(), extintor.codExtintor(),
                extintor.localizacao(), autor.nome(), autor.email(),
                ocorrencia.criadoEm().atZoneSameInstant(fusoHorario).format(DATA_HORA), efeito(ocorrencia),
                ocorrencia.descricao(), ocorrencia.foto());
        try {
            envio.enviar(ModeloEmailOcorrencia.montar(aviso, gestores));
            log.info("Aviso da ocorrência {} enviado a {} Gestor(es).", ocorrencia.idOcorrencia(), gestores.size());
        } catch (EnvioEmailException e) {
            log.error("Falha ao enviar o aviso da ocorrência {} por e-mail. A ocorrência continua registrada.",
                    ocorrencia.idOcorrencia(), e);
        }
    }

    private static String efeito(OcorrenciaRegistrada ocorrencia) {
        return switch (ocorrencia.tipo().getEfeito()) {
            case PENDENTE_RECARGA -> "ficou pendente de recarga.";
            case DESATIVAR -> "foi desativado.";
            case NENHUM -> null;
        };
    }
}
