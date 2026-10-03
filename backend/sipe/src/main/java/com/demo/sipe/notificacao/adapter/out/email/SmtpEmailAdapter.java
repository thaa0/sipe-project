package com.demo.sipe.notificacao.adapter.out.email;

import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import com.demo.sipe.notificacao.application.port.out.EnvioEmailPort;
import com.demo.sipe.notificacao.domain.exception.EnvioEmailException;
import com.demo.sipe.notificacao.domain.model.Email;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

/**
 * Envio pelo SMTP institucional (Spring Mail). Servidor e credenciais vêm de SMTP_* (ver application.yaml).
 */
@Component
class SmtpEmailAdapter implements EnvioEmailPort {

    private final JavaMailSender mailSender;
    private final String remetente;

    SmtpEmailAdapter(JavaMailSender mailSender, @Value("${sipe.email.remetente}") String remetente) {
        this.mailSender = mailSender;
        this.remetente = remetente;
    }

    @Override
    public void enviar(Email email) {
        try {
            MimeMessage mensagem = mailSender.createMimeMessage();
            MimeMessageHelper ajudante = new MimeMessageHelper(mensagem, !email.anexos().isEmpty(),
                    StandardCharsets.UTF_8.name());
            ajudante.setFrom(remetente);
            ajudante.setTo(email.destinatarios().toArray(String[]::new));
            ajudante.setSubject(email.assunto());
            ajudante.setText(email.corpo(), false);
            for (Email.Anexo anexo : email.anexos()) {
                ajudante.addAttachment(anexo.nome(), new ByteArrayResource(anexo.conteudo()), anexo.tipoMime());
            }
            mailSender.send(mensagem);
        } catch (MailException | MessagingException e) {
            throw new EnvioEmailException("Falha no envio do e-mail: " + e.getMessage(), e);
        }
    }
}
