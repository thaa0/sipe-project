package com.demo.sipe;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;

import javax.imageio.ImageIO;

/**
 * Imagens reais (pequenas) para testes de upload.
 */
public final class Imagens {

	private Imagens() {
	}

	public static byte[] png(Color cor) {
		return gerar("png", cor);
	}

	public static byte[] jpeg(Color cor) {
		return gerar("jpg", cor);
	}

	private static byte[] gerar(String formato, Color cor) {
		BufferedImage imagem = new BufferedImage(40, 30, BufferedImage.TYPE_INT_RGB);
		var g = imagem.createGraphics();
		g.setColor(cor);
		g.fillRect(0, 0, 40, 30);
		g.dispose();
		try (ByteArrayOutputStream saida = new ByteArrayOutputStream()) {
			ImageIO.write(imagem, formato, saida);
			return saida.toByteArray();
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}
}
