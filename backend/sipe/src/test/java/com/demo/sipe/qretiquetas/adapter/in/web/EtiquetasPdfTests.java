package com.demo.sipe.qretiquetas.adapter.in.web;

import static com.demo.sipe.SegurancaTeste.comoPerfil;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.awt.image.BufferedImage;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.demo.sipe.TesteIntegracao;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.DecodeHintType;
import com.google.zxing.Result;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.multi.qrcode.QRCodeMultiReader;
import com.jayway.jsonpath.JsonPath;

@TesteIntegracao
class EtiquetasPdfTests {

	private static final String URL = "/api/v1/extintores/etiquetas";

	@Autowired
	private MockMvc mockMvc;

	@Test
	void dezExtintoresGeramUmPdfComDezEtiquetasCujosQrsSaoOsUuids() throws Exception {
		Map<String, String> codigoPorId = criar(10);

		byte[] pdf = gerar(new ArrayList<>(codigoPorId.keySet()))
				.andExpect(status().isOk())
				.andExpect(content().contentType(MediaType.APPLICATION_PDF))
				.andExpect(header().string("Content-Disposition", Matchers.containsString("etiquetas-extintores.pdf")))
				.andReturn().getResponse().getContentAsByteArray();

		try (PDDocument documento = Loader.loadPDF(pdf)) {
			assertThat(documento.getNumberOfPages()).isEqualTo(1);
			assertThat(qrsDecodificados(documento)).containsExactlyInAnyOrderElementsOf(codigoPorId.keySet());
			String texto = new PDFTextStripper().getText(documento);
			codigoPorId.values().forEach(cod -> assertThat(texto).contains(cod));
		}
	}

	/** O navegador (via BFF) pede PDF ou JSON: sucesso vem em PDF e erro em JSON. */
	@Test
	void acceptDoNavegadorRecebePdfOuErroEmJson() throws Exception {
		List<String> ids = new ArrayList<>(criar(1).keySet());
		String aceita = "application/pdf, application/json";

		mockMvc.perform(post(URL).with(comoPerfil(Perfil.GESTOR)).accept(aceita).contentType(MediaType.APPLICATION_JSON)
						.content("{\"ids\": [\"" + ids.get(0) + "\"]}"))
				.andExpect(status().isOk())
				.andExpect(content().contentType(MediaType.APPLICATION_PDF));
		mockMvc.perform(post(URL).with(comoPerfil(Perfil.GESTOR)).accept(aceita).contentType(MediaType.APPLICATION_JSON)
						.content("{\"ids\": []}"))
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.codigo").value("SELECAO_INVALIDA"));
	}

	@Test
	void maisDeVinteEQuatroQuebraEmOutraPagina() throws Exception {
		Map<String, String> codigoPorId = criar(26);

		byte[] pdf = gerar(new ArrayList<>(codigoPorId.keySet())).andExpect(status().isOk())
				.andReturn().getResponse().getContentAsByteArray();

		try (PDDocument documento = Loader.loadPDF(pdf)) {
			assertThat(documento.getNumberOfPages()).isEqualTo(2);
			assertThat(qrsDecodificados(documento)).hasSize(26);
		}
	}

	@Test
	void idInexistenteRetorna422ENenhumPdf() throws Exception {
		List<String> ids = new ArrayList<>(criar(2).keySet());
		String fantasma = UUID.randomUUID().toString();
		ids.add(fantasma);

		gerar(ids)
				.andExpect(status().isUnprocessableContent())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$.codigo").value("SELECAO_INVALIDA"))
				.andExpect(jsonPath("$.detalhes[0].mensagem", Matchers.containsString(fantasma)));
	}

	@Test
	void selecaoVaziaOuAusenteEInvalida() throws Exception {
		gerar(List.of()).andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.codigo").value("SELECAO_INVALIDA"));
		mockMvc.perform(post(URL).with(comoPerfil(Perfil.GESTOR)).contentType(MediaType.APPLICATION_JSON).content("{}"))
				.andExpect(status().isUnprocessableContent());
	}

	@Test
	void inspetorEAdminRecebem403() throws Exception {
		mockMvc.perform(post(URL).with(comoPerfil(Perfil.INSPETOR)).contentType(MediaType.APPLICATION_JSON)
						.content("{\"ids\": []}"))
				.andExpect(status().isForbidden());
		mockMvc.perform(post(URL).with(comoPerfil(Perfil.ADMIN)).contentType(MediaType.APPLICATION_JSON)
						.content("{\"ids\": []}"))
				.andExpect(status().isForbidden());
	}

	/** Renderiza cada página e lê todos os QRs dela. */
	private static List<String> qrsDecodificados(PDDocument documento) throws Exception {
		PDFRenderer renderizador = new PDFRenderer(documento);
		List<String> conteudos = new ArrayList<>();
		for (int pagina = 0; pagina < documento.getNumberOfPages(); pagina++) {
			BufferedImage imagem = renderizador.renderImageWithDPI(pagina, 200);
			BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(new BufferedImageLuminanceSource(imagem)));
			Result[] resultados = new QRCodeMultiReader().decodeMultiple(bitmap,
					Map.of(DecodeHintType.TRY_HARDER, Boolean.TRUE));
			Arrays.stream(resultados).map(Result::getText).forEach(conteudos::add);
		}
		return conteudos;
	}

	private ResultActions gerar(List<String> ids) throws Exception {
		String lista = ids.stream().map(id -> "\"" + id + "\"").collect(Collectors.joining(","));
		return mockMvc.perform(post(URL).with(comoPerfil(Perfil.GESTOR)).contentType(MediaType.APPLICATION_JSON)
				.content("{\"ids\": [" + lista + "]}"));
	}

	private Map<String, String> criar(int quantidade) throws Exception {
		String prefixo = "ET" + UUID.randomUUID().toString().substring(0, 5) + "-";
		Map<String, String> codigoPorId = new java.util.LinkedHashMap<>();
		for (int i = 1; i <= quantidade; i++) {
			String cod = prefixo + i;
			String corpo = """
					{"cod_extintor": "%s", "tipo_agente": "agua", "capacidade": "10 L", "data_fabricacao": "2025-01-01",
					 "data_ultima_inspecao": "%s", "localizacao": "Bloco E"}
					""".formatted(cod, LocalDate.now());
			String id = JsonPath.read(mockMvc.perform(post("/api/v1/extintores").with(comoPerfil(Perfil.GESTOR))
							.contentType(MediaType.APPLICATION_JSON).content(corpo))
					.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id_extintor");
			codigoPorId.put(id, cod);
		}
		return codigoPorId;
	}
}
