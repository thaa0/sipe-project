package com.demo.sipe.notificacao.application.service;

import java.time.ZoneId;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.demo.sipe.notificacao.application.port.in.NotificarInspecaoNaoRegistradaUseCase;
import com.demo.sipe.notificacao.application.port.out.EnvioEmailPort;
import com.demo.sipe.notificacao.application.port.out.UsuariosNotificacaoPort;
import com.demo.sipe.notificacao.application.port.out.UsuariosNotificacaoPort.Contato;
import com.demo.sipe.notificacao.domain.exception.EnvioEmailException;
import com.demo.sipe.notificacao.domain.model.InspecaoNaoRegistrada;
import com.demo.sipe.notificacao.domain.model.ModeloEmailInspecaoNaoRegistrada;

public class NotificarInspecaoNaoRegistradaService implements NotificarInspecaoNaoRegistradaUseCase {

    private static final Logger log = LoggerFactory.getLogger(NotificarInspecaoNaoRegistradaService.class);

    private final UsuariosNotificacaoPort usuarios;
    private final EnvioEmailPort envio;
    private final ZoneId fusoHorario;

    public NotificarInspecaoNaoRegistradaService(UsuariosNotificacaoPort usuarios, EnvioEmailPort envio,
            ZoneId fusoHorario) {
        this.usuarios = usuarios;
        this.envio = envio;
        this.fusoHorario = fusoHorario;
    }

    @Override
    public void notificar(InspecaoNaoRegistrada inspecao) {
        List<String> gestores = usuarios.emailsGestoresAtivos();
        if (gestores.isEmpty()) {
            log.error("Inspeção não registrada ({}) sem destinatário: não há Gestor ativo. O aparelho manterá a "
                    + "pendência.", inspecao.codigoInformado());
            throw new EnvioEmailException("Nenhum Gestor ativo para receber o aviso", null);
        }
        Contato inspetor = usuarios.contato(inspecao.inspetorId()).orElse(new Contato("(usuário não encontrado)", "-"));
        try {
            envio.enviar(ModeloEmailInspecaoNaoRegistrada.montar(inspecao, inspetor.nome(), inspetor.email(),
                    fusoHorario, gestores));
        } catch (EnvioEmailException e) {
            log.error("Falha ao enviar o aviso de inspeção não registrada ({}).", inspecao.codigoInformado(), e);
            throw e;
        }
    }
}
