package com.demo.sipe;

import jakarta.mail.BodyPart;
import jakarta.mail.Multipart;
import jakarta.mail.internet.MimeMessage;

/**
 * Leitura de e-mails recebidos pelo GreenMail nos testes.
 */
public final class EmailsTeste {

	private EmailsTeste() {
	}

	/** Corpo em texto já decodificado, procurando a parte text/plain (também dentro de partes aninhadas). */
	public static String texto(MimeMessage mensagem) {
		try {
			Object conteudo = mensagem.getContent();
			String texto = conteudo instanceof Multipart partes ? textoDe(partes) : (String) conteudo;
			if (texto == null) {
				throw new IllegalStateException("E-mail sem parte de texto");
			}
			return texto;
		} catch (Exception e) {
			throw new IllegalStateException(e);
		}
	}

	private static String textoDe(Multipart partes) throws Exception {
		for (int i = 0; i < partes.getCount(); i++) {
			BodyPart parte = partes.getBodyPart(i);
			if (parte.isMimeType("text/plain")) {
				return (String) parte.getContent();
			}
			if (parte.getContent() instanceof Multipart internas) {
				String texto = textoDe(internas);
				if (texto != null) {
					return texto;
				}
			}
		}
		return null;
	}
}
