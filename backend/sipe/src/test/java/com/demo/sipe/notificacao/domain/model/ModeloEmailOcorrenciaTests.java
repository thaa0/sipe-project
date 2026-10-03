package com.demo.sipe.notificacao.domain.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

class ModeloEmailOcorrenciaTests {

	private static AvisoOcorrencia aviso(String efeito, byte[] foto) {
		return new AvisoOcorrencia("Uso emergencial", "EXT-001", "Bloco A, corredor 2", "Inês Inspetora",
				"ines@ifba.edu.br", "03/10/2026 às 14:30", efeito, "Usado no princípio de incêndio", foto);
	}

	@Test
	void montaAssuntoECorpoComTodosOsCampos() {
		Email email = ModeloEmailOcorrencia.montar(aviso("ficou pendente de recarga.", null),
				List.of("g1@ifba.edu.br", "g2@ifba.edu.br"));

		assertThat(email.assunto()).isEqualTo("[SIPE] Ocorrência: Uso emergencial (EXT-001)");
		assertThat(email.destinatarios()).containsExactly("g1@ifba.edu.br", "g2@ifba.edu.br");
		assertThat(email.corpo()).contains("Tipo: Uso emergencial", "Extintor: EXT-001",
				"Localização: Bloco A, corredor 2", "Aberta por: Inês Inspetora (ines@ifba.edu.br)",
				"Data e hora: 03/10/2026 às 14:30", "Situação do extintor: ficou pendente de recarga.",
				"Descrição:\nUsado no princípio de incêndio");
		assertThat(email.corpo()).doesNotContain("foto");
		assertThat(email.anexos()).isEmpty();
	}

	@Test
	void anexaAFotoESemEfeitoOmiteASituacao() {
		byte[] foto = { (byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 1 };

		Email email = ModeloEmailOcorrencia.montar(aviso(null, foto), List.of("g@ifba.edu.br"));

		assertThat(email.corpo()).doesNotContain("Situação do extintor").contains("A foto enviada está anexa.");
		assertThat(email.anexos()).singleElement().satisfies(anexo -> {
			assertThat(anexo.nome()).isEqualTo("foto-ocorrencia.jpg");
			assertThat(anexo.tipoMime()).isEqualTo("image/jpeg");
			assertThat(anexo.conteudo()).isEqualTo(foto);
		});
	}
}
