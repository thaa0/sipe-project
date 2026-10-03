package com.demo.sipe.extintores.adapter.in.web;

import static com.demo.sipe.SegurancaTeste.comoPerfil;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.demo.sipe.TesteIntegracao;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.demo.sipe.extintores.application.port.out.ExtintorRepositoryPort;

@TesteIntegracao
class LoteExtintoresTests {

	private static final String URL = "/api/v1/extintores/lote";
	private static final String CABECALHO = "cod_extintor;tipo_agente;capacidade;data_fabricacao;data_ultima_recarga;"
			+ "data_ultimo_teste_hidrostatico;data_ultima_inspecao;localizacao";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ExtintorRepositoryPort extintores;

	private final String prefixo = "L" + UUID.randomUUID().toString().substring(0, 6) + "-";

	private String linha(String cod, String tipo, String fabricacao) {
		return prefixo + cod + ";" + tipo + ";6 kg;" + fabricacao + ";;;01-09-2026;Bloco A";
	}

	@Test
	void arquivoValidoCriaTodosEDevolveAQuantidade() throws Exception {
		String csv = String.join("\r\n", CABECALHO, linha("1", "po_quimico", "15-01-2025"), linha("2", "agua", "15-01-2025"),
				prefixo + "3;co2;4 kg;10-02-2025;10-08-2026;;01-09-2026;\"Bloco B; sala 2\"") + "\r\n";

		enviar(csv).andExpect(status().isCreated()).andExpect(jsonPath("$.total_criados").value(3));

		assertThat(extintores.codigosExistentes(List.of(prefixo + "1", prefixo + "2", prefixo + "3"))).hasSize(3);
	}

	@Test
	void codigoRepetidoNoArquivoRejeitaTudo() throws Exception {
		String csv = String.join("\n", CABECALHO, linha("1", "agua", "15-01-2025"), linha("2", "agua", "15-01-2025"),
				linha("1", "co2", "15-01-2025"));

		enviar(csv)
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.codigo").value("LOTE_INVALIDO"))
				.andExpect(jsonPath("$.detalhes[0].linha").value(4))
				.andExpect(jsonPath("$.detalhes[0].coluna").value("cod_extintor"))
				.andExpect(jsonPath("$.detalhes[0].mensagem", Matchers.containsString("linha 2")));
		assertThat(extintores.codigosExistentes(List.of(prefixo + "1", prefixo + "2"))).isEmpty();
	}

	@Test
	void codigoJaCadastradoNoBancoRejeitaTudo() throws Exception {
		enviar(String.join("\n", CABECALHO, linha("1", "agua", "15-01-2025"))).andExpect(status().isCreated());

		enviar(String.join("\n", CABECALHO, linha("2", "agua", "15-01-2025"), linha("1", "agua", "15-01-2025")))
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.detalhes[0].linha").value(3))
				.andExpect(jsonPath("$.detalhes[0].mensagem", Matchers.containsString("Já existe")));
		assertThat(extintores.codigosExistentes(List.of(prefixo + "2"))).isEmpty();
	}

	@Test
	void dataForaDoFormatoNaLinha5EApontada() throws Exception {
		String csv = String.join("\n", CABECALHO, linha("1", "agua", "15-01-2025"), linha("2", "agua", "15-01-2025"),
				linha("3", "agua", "15-01-2025"), linha("4", "agua", "2025/03/10"));

		enviar(csv)
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.detalhes.length()").value(1))
				.andExpect(jsonPath("$.detalhes[0].linha").value(5))
				.andExpect(jsonPath("$.detalhes[0].coluna").value("data_fabricacao"))
				.andExpect(jsonPath("$.detalhes[0].mensagem", Matchers.containsString("DD-MM-AAAA")));
		assertThat(extintores.codigosExistentes(List.of(prefixo + "1", prefixo + "2", prefixo + "3"))).isEmpty();
	}

	@Test
	void tipoDesconhecidoEObrigatorioVazioSaoTodosReportados() throws Exception {
		String csv = String.join("\n", CABECALHO, linha("1", "espuma", "15-01-2025"),
				prefixo + "2;agua;;15-01-2025;;;;Bloco A");

		enviar(csv)
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.detalhes[*].linha", Matchers.contains(2, 3, 3)))
				.andExpect(jsonPath("$.detalhes[*].coluna",
						Matchers.contains("tipo_agente", "capacidade", "data_ultima_inspecao")));
	}

	@Test
	void codigoRepetidoEReportadoMesmoNumaLinhaComOutrosErros() throws Exception {
		String csv = String.join("\n", CABECALHO, linha("9", "agua", "15-01-2025"), linha("9", "espuma", "2025/03/10"));

		enviar(csv)
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.detalhes[*].linha", Matchers.everyItem(Matchers.is(3))))
				.andExpect(jsonPath("$.detalhes[*].coluna",
						Matchers.containsInAnyOrder("tipo_agente", "data_fabricacao", "cod_extintor")));
	}

	@Test
	void cabecalhoDiferenteERejeitado() throws Exception {
		enviar(CABECALHO.replace("localizacao", "local") + "\n" + linha("1", "agua", "15-01-2025"))
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.detalhes[0].linha").value(1))
				.andExpect(jsonPath("$.detalhes[0].mensagem", Matchers.startsWith("Cabeçalho inválido")));
	}

	@Test
	void planilhaSalvaComVirgulaExplicaOSeparador() throws Exception {
		String csv = CABECALHO.replace(";", ",") + "\n" + prefixo + "1,co2,7,11/02/23,,,14/02/23,bloco b 21";

		enviar(csv)
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.detalhes[0].linha").value(1))
				.andExpect(jsonPath("$.detalhes[0].mensagem", Matchers.startsWith("A planilha está separada por vírgula")));
	}

	@Test
	void dataComBarraOuAnoCurtoMostraOExemplo() throws Exception {
		enviar(String.join("\n", CABECALHO, linha("1", "agua", "11/02/23")))
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.detalhes[0].mensagem",
						Matchers.allOf(Matchers.containsString("11/02/23"), Matchers.containsString("ex.: 11-02-2023"))));
	}

	@Test
	void arquivoVazioOuSoComCabecalhoERejeitado() throws Exception {
		enviar("").andExpect(status().isUnprocessableContent()).andExpect(jsonPath("$.codigo").value("LOTE_INVALIDO"));
		enviar(CABECALHO + "\n\n").andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.detalhes[0].mensagem", Matchers.containsString("não tem extintores")));
	}

	@Test
	void semArquivoRetorna400EOutrosPerfisRecebem403() throws Exception {
		mockMvc.perform(multipart(URL).with(comoPerfil(Perfil.GESTOR))).andExpect(status().isBadRequest());
		mockMvc.perform(multipart(URL).file(arquivo(CABECALHO)).with(comoPerfil(Perfil.INSPETOR)))
				.andExpect(status().isForbidden());
		mockMvc.perform(get(URL + "/modelo").with(comoPerfil(Perfil.ADMIN))).andExpect(status().isForbidden());
	}

	@Test
	void modeloTemSoOCabecalhoPadrao() throws Exception {
		byte[] conteudo = mockMvc.perform(get(URL + "/modelo").with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isOk())
				.andExpect(header().string("Content-Type", Matchers.startsWith("text/csv")))
				.andExpect(header().string("Content-Disposition", Matchers.containsString("modelo-extintores.csv")))
				.andReturn().getResponse().getContentAsByteArray();

		assertThat(new String(conteudo, StandardCharsets.UTF_8)).isEqualTo("﻿" + CABECALHO + "\r\n");
	}

	private ResultActions enviar(String csv) throws Exception {
		return mockMvc.perform(multipart(URL).file(arquivo(csv)).with(comoPerfil(Perfil.GESTOR)));
	}

	private static MockMultipartFile arquivo(String csv) {
		return new MockMultipartFile("arquivo", "extintores.csv", "text/csv", csv.getBytes(StandardCharsets.UTF_8));
	}
}
