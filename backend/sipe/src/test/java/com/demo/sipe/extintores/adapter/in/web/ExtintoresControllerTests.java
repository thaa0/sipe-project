package com.demo.sipe.extintores.adapter.in.web;

import static com.demo.sipe.SegurancaTeste.comoPerfil;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.util.UUID;

import javax.imageio.ImageIO;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.demo.sipe.TesteIntegracao;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeReader;
import com.jayway.jsonpath.JsonPath;

@TesteIntegracao
class ExtintoresControllerTests {

	private static final String URL = "/api/v1/extintores";

	@Autowired
	private MockMvc mockMvc;

	@Test
	void gestorCadastraExtintorAtivoComUuidSituacaoEVencimentos() throws Exception {
		String cod = codUnico();
		LocalDate hoje = LocalDate.now();
		LocalDate fabricacao = hoje.minusMonths(2);

		cadastrar(Perfil.GESTOR, corpo(cod, "po_quimico", fabricacao.toString(), null, hoje.toString()))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id_extintor", Matchers.matchesPattern("[0-9a-f-]{36}")))
				.andExpect(jsonPath("$.cod_extintor").value(cod))
				.andExpect(jsonPath("$.tipo_agente").value("po_quimico"))
				.andExpect(jsonPath("$.ativo").value(true))
				.andExpect(jsonPath("$.situacao").value("em_dia"))
				.andExpect(jsonPath("$.data_fabricacao").value(fabricacao.toString()))
				.andExpect(jsonPath("$.data_ultima_recarga").doesNotExist())
				.andExpect(jsonPath("$.vencimentos.recarga").value(fabricacao.plusMonths(12).toString()))
				.andExpect(jsonPath("$.vencimentos.teste_hidrostatico").value(fabricacao.plusMonths(60).toString()))
				.andExpect(jsonPath("$.vencimentos.inspecao").value(hoje.plusDays(90).toString()));
	}

	@Test
	void recargaVencidaNasceVencido() throws Exception {
		cadastrar(Perfil.GESTOR, corpo(codUnico(), "co2", "2020-01-01", "2021-01-01", LocalDate.now().toString()))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.situacao").value("vencido"));
	}

	@Test
	void codigoDuplicadoMesmoComEspacosRetorna409() throws Exception {
		String cod = codUnico();
		cadastrar(Perfil.GESTOR, corpo(cod, "agua", "2025-01-01", null, "2026-09-01")).andExpect(status().isCreated());

		cadastrar(Perfil.GESTOR, corpo("  " + cod + " ", "agua", "2025-01-01", null, "2026-09-01"))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.codigo").value("COD_EXTINTOR_DUPLICADO"));
	}

	@Test
	void camposAusentesOuTipoInvalidoRetornam422ApontandoOsCampos() throws Exception {
		cadastrar(Perfil.GESTOR, "{\"cod_extintor\": \"X\", \"tipo_agente\": \"espuma\", \"data_fabricacao\": \"01/01/2025\"}")
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.codigo").value("DADOS_INVALIDOS"))
				.andExpect(jsonPath("$.detalhes[*].campo", Matchers.containsInAnyOrder("tipo_agente", "capacidade",
						"data_fabricacao", "data_ultima_inspecao", "localizacao")));
	}

	@ParameterizedTest
	@ValueSource(strings = { "INSPETOR", "ADMIN" })
	void inspetorEAdminNaoCadastram(Perfil perfil) throws Exception {
		cadastrar(perfil, corpo(codUnico(), "agua", "2025-01-01", null, "2026-09-01"))
				.andExpect(status().isForbidden());
	}

	@Test
	void qrCodeEUmPngCujoConteudoEExatamenteOUuid() throws Exception {
		String id = JsonPath.read(cadastrar(Perfil.GESTOR, corpo(codUnico(), "agua", "2025-01-01", null, "2026-09-01"))
				.andReturn().getResponse().getContentAsString(), "$.id_extintor");

		byte[] png = mockMvc.perform(get(URL + "/" + id + "/qrcode").with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isOk())
				.andExpect(content().contentType(MediaType.IMAGE_PNG))
				.andReturn().getResponse().getContentAsByteArray();

		var imagem = ImageIO.read(new ByteArrayInputStream(png));
		var bitmap = new BinaryBitmap(new HybridBinarizer(new BufferedImageLuminanceSource(imagem)));
		assertThat(new QRCodeReader().decode(bitmap).getText()).isEqualTo(id);
	}

	@Test
	void qrCodeDeExtintorInexistenteRetorna404EOutrosPerfisRecebem403() throws Exception {
		mockMvc.perform(get(URL + "/" + UUID.randomUUID() + "/qrcode").with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.codigo").value("EXTINTOR_NAO_ENCONTRADO"));
		mockMvc.perform(get(URL + "/" + UUID.randomUUID() + "/qrcode").with(comoPerfil(Perfil.INSPETOR)))
				.andExpect(status().isForbidden());
	}

	@Test
	void semTokenRetorna401() throws Exception {
		mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("{}"))
				.andExpect(status().isUnauthorized());
	}

	private ResultActions cadastrar(Perfil perfil, String corpo) throws Exception {
		return mockMvc.perform(post(URL).with(comoPerfil(perfil)).contentType(MediaType.APPLICATION_JSON).content(corpo));
	}

	private static String corpo(String cod, String tipo, String fabricacao, String recarga, String inspecao) {
		return """
				{"cod_extintor": "%s", "tipo_agente": "%s", "capacidade": "6 kg", "data_fabricacao": "%s",
				 "data_ultima_recarga": %s, "data_ultima_inspecao": "%s", "localizacao": "Bloco A, corredor 2"}
				""".formatted(cod, tipo, fabricacao, recarga == null ? "null" : "\"" + recarga + "\"", inspecao);
	}

	private static String codUnico() {
		return "EXT-" + UUID.randomUUID().toString().substring(0, 8);
	}
}
