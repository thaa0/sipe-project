package com.demo.sipe.compartilhado.domain.foto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.awt.Color;
import java.util.Arrays;

import org.junit.jupiter.api.Test;

import com.demo.sipe.Imagens;

class FotoJpegTests {

	@Test
	void semArquivoEhOpcional() {
		assertThat(FotoJpeg.opcional(null)).isEmpty();
		assertThat(FotoJpeg.opcional(new byte[0])).isEmpty();
	}

	@Test
	void aceitaJpeg() {
		byte[] jpeg = Imagens.jpeg(Color.RED);
		FotoJpeg foto = FotoJpeg.opcional(jpeg).orElseThrow();
		assertThat(foto.getConteudo()).isEqualTo(jpeg);
		assertThat(foto.getTipoMime()).isEqualTo("image/jpeg");
	}

	@Test
	void recusaOutroFormatoEArquivoMinusculo() {
		assertThatThrownBy(() -> FotoJpeg.opcional(Imagens.png(Color.RED)))
				.isInstanceOf(FotoInvalidaException.class).hasMessageContaining("JPEG");
		assertThatThrownBy(() -> FotoJpeg.opcional(new byte[] { (byte) 0xFF }))
				.isInstanceOf(FotoInvalidaException.class);
	}

	@Test
	void limiteDeUmMegabyte() {
		assertThat(FotoJpeg.opcional(jpegComTamanho(FotoJpeg.TAMANHO_MAXIMO_BYTES))).isPresent();
		assertThatThrownBy(() -> FotoJpeg.opcional(jpegComTamanho(FotoJpeg.TAMANHO_MAXIMO_BYTES + 1)))
				.isInstanceOf(FotoInvalidaException.class).hasMessageContaining("1 MB");
	}

	static byte[] jpegComTamanho(int tamanho) {
		byte[] conteudo = Arrays.copyOf(Imagens.jpeg(Color.BLUE), tamanho);
		return conteudo;
	}
}
