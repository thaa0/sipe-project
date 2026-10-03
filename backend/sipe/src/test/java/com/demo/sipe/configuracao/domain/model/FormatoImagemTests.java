package com.demo.sipe.configuracao.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.awt.Color;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;

import org.junit.jupiter.api.Test;

import com.demo.sipe.Imagens;
import com.demo.sipe.compartilhado.domain.exception.RegraNegocioException;

class FormatoImagemTests {

	@Test
	void reconhecePngEJpegPeloConteudo() {
		assertThat(FormatoImagem.detectar(Imagens.png(Color.RED))).contains(FormatoImagem.PNG);
		assertThat(FormatoImagem.detectar(Imagens.jpeg(Color.RED))).contains(FormatoImagem.JPEG);
		assertThat(FormatoImagem.detectar("%PDF-1.7".getBytes(StandardCharsets.US_ASCII))).isEmpty();
		assertThat(FormatoImagem.detectar(new byte[] { (byte) 0x89 })).isEmpty();
	}

	@Test
	void plantaRecusaFormatoETamanho() {
		byte[] png = Imagens.png(Color.BLUE);

		assertThat(PlantaBaixa.nova(png, 1024 * 1024, OffsetDateTime.now()).getTipoMime()).isEqualTo("image/png");
		assertThatThrownBy(() -> PlantaBaixa.nova("texto".getBytes(StandardCharsets.UTF_8), 1024, OffsetDateTime.now()))
				.isInstanceOf(RegraNegocioException.class).hasFieldOrPropertyWithValue("codigo", "FORMATO_INVALIDO");
		assertThatThrownBy(() -> PlantaBaixa.nova(png, png.length - 1, OffsetDateTime.now()))
				.isInstanceOf(RegraNegocioException.class).hasFieldOrPropertyWithValue("codigo", "ARQUIVO_MUITO_GRANDE");
	}
}
