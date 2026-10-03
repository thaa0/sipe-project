package com.demo.sipe.notificacao.application.service;

import java.time.Clock;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import com.demo.sipe.compartilhado.domain.exception.ServicoIndisponivelException;
import com.demo.sipe.notificacao.application.port.in.EnviarEmailTesteUseCase;
import com.demo.sipe.notificacao.application.port.out.EnvioEmailPort;
import com.demo.sipe.notificacao.application.port.out.UsuariosNotificacaoPort;
import com.demo.sipe.notificacao.application.port.out.UsuariosNotificacaoPort.Contato;
import com.demo.sipe.notificacao.domain.exception.EnvioEmailException;
import com.demo.sipe.notificacao.domain.model.ModeloEmailTeste;

public class EnviarEmailTesteService implements EnviarEmailTesteUseCase {

    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");

    private final UsuariosNotificacaoPort usuarios;
    private final EnvioEmailPort envio;
    private final Clock relogio;
    private final ZoneId fusoHorario;

    public EnviarEmailTesteService(UsuariosNotificacaoPort usuarios, EnvioEmailPort envio, Clock relogio,
            ZoneId fusoHorario) {
        this.usuarios = usuarios;
        this.envio = envio;
        this.relogio = relogio;
        this.fusoHorario = fusoHorario;
    }

    @Override
    public String enviar(UUID idAdmin) {
        Contato admin = usuarios.contato(idAdmin)
                .orElseThrow(() -> new IllegalStateException("Usuário autenticado inexistente: " + idAdmin));
        try {
            envio.enviar(ModeloEmailTeste.montar(admin.email(), admin.nome(),
                    ZonedDateTime.now(relogio.withZone(fusoHorario)).format(DATA_HORA)));
        } catch (EnvioEmailException e) {
            throw new ServicoIndisponivelException("ENVIO_EMAIL_FALHOU",
                    "O servidor de e-mail recusou ou não respondeu. Confira as variáveis SMTP_*. Detalhe: "
                            + e.getMessage());
        }
        return admin.email();
    }
}
