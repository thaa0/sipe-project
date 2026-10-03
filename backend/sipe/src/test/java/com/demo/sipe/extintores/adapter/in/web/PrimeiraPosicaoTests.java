package com.demo.sipe.extintores.adapter.in.web;

import static com.demo.sipe.SegurancaTeste.comoPerfil;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.awt.Color;
import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.demo.sipe.Imagens;
import com.demo.sipe.TesteIntegracao;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.jayway.jsonpath.JsonPath;

/**
 * SIPE-31: o Inspetor marca na planta, durante a inspeção, o ponto de um extintor que ainda não tem posição.
 */
@TesteIntegracao
class PrimeiraPosicaoTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private JdbcTemplate jdbc;

	private String extintor;

	@BeforeEach
	void preparar() throws Exception {
		enviarPlanta();
		extintor = criarExtintor();
	}

	@Test
	void inspetorMarcaOPontoEOGestorPassaAVerNaPlanta() throws Exception {
		contexto().andExpect(jsonPath("$.posicionado").value(false));

		marcar("0.4", "0.6").andExpect(status().isOk())
				.andExpect(jsonPath("$.id_extintor").value(extintor))
				.andExpect(jsonPath("$.posicao_x").value(0.4))
				.andExpect(jsonPath("$.posicao_y").value(0.6));

		contexto().andExpect(jsonPath("$.posicionado").value(true));
		mockMvc.perform(get("/api/v1/planta-baixa/extintores").with(comoPerfil(Perfil.GESTOR)))
				.andExpect(jsonPath("$[?(@.id_extintor == '" + extintor + "')].posicao_x").value(0.4));
	}

	@Test
	void extintorJaPosicionadoNaoPodeSerAlteradoPeloInspetor() throws Exception {
		marcar("0.1", "0.1").andExpect(status().isOk());

		marcar("0.9", "0.9").andExpect(status().isConflict())
				.andExpect(jsonPath("$.codigo").value("EXTINTOR_JA_POSICIONADO"));
		mockMvc.perform(get("/api/v1/extintores/" + extintor).with(comoPerfil(Perfil.GESTOR)))
				.andExpect(jsonPath("$.posicao_x").value(0.1));
	}

	@Test
	void semPlantaRetornaPlantaInexistente() throws Exception {
		jdbc.update("delete from planta_baixa");
		try {
			marcar("0.5", "0.5").andExpect(status().isUnprocessableContent())
					.andExpect(jsonPath("$.codigo").value("PLANTA_INEXISTENTE"));
		} finally {
			enviarPlanta();
		}
	}

	@Test
	void coordenadaInvalidaEExtintorDesativado() throws Exception {
		marcar("1.2", "0.5").andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.codigo").value("POSICAO_INVALIDA"));

		mockMvc.perform(post("/api/v1/extintores/" + extintor + "/desativar").with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isOk());
		marcar("0.5", "0.5").andExpect(status().isNotFound());
		mockMvc.perform(put("/api/v1/inspecao/extintor/" + UUID.randomUUID() + "/posicao")
				.with(comoPerfil(Perfil.INSPETOR)).contentType(MediaType.APPLICATION_JSON)
				.content("{\"posicao_x\": 0.5, \"posicao_y\": 0.5}")).andExpect(status().isNotFound());
	}

	@Test
	void inspetorVeAPlanta() throws Exception {
		mockMvc.perform(get("/api/v1/planta-baixa").with(comoPerfil(Perfil.INSPETOR))).andExpect(status().isOk());
		mockMvc.perform(get("/api/v1/planta-baixa/metadados").with(comoPerfil(Perfil.INSPETOR)))
				.andExpect(status().isOk());
		mockMvc.perform(multipart(HttpMethod.PUT, "/api/v1/planta-baixa")
				.file(new MockMultipartFile("arquivo", "p.png", "image/png", Imagens.png(Color.WHITE)))
				.with(comoPerfil(Perfil.INSPETOR))).andExpect(status().isForbidden());
	}

	@Test
	void inspetorVeOsExtintoresNaPlantaEOResumoMasNaoGerencia() throws Exception {
		marcar("0.3", "0.3").andExpect(status().isOk());

		mockMvc.perform(get("/api/v1/planta-baixa/extintores").with(comoPerfil(Perfil.INSPETOR)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@.id_extintor == '" + extintor + "')].situacao").value("em_dia"));
		mockMvc.perform(get("/api/v1/extintores/" + extintor).with(comoPerfil(Perfil.INSPETOR)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.vencimentos.inspecao").isNotEmpty());
		mockMvc.perform(get("/api/v1/extintores").with(comoPerfil(Perfil.INSPETOR))).andExpect(status().isForbidden());
		mockMvc.perform(put("/api/v1/extintores/" + extintor + "/posicao").with(comoPerfil(Perfil.INSPETOR))
				.contentType(MediaType.APPLICATION_JSON).content("{\"posicao_x\": 0.9, \"posicao_y\": 0.9}"))
				.andExpect(status().isForbidden());
		mockMvc.perform(post("/api/v1/extintores/" + extintor + "/desativar").with(comoPerfil(Perfil.INSPETOR)))
				.andExpect(status().isForbidden());
		mockMvc.perform(get("/api/v1/planta-baixa/extintores").with(comoPerfil(Perfil.ADMIN)))
				.andExpect(status().isForbidden());
	}

	@ParameterizedTest
	@ValueSource(strings = { "ADMIN", "GESTOR" })
	void soOInspetorUsaEsteEndpoint(Perfil perfil) throws Exception {
		mockMvc.perform(put("/api/v1/inspecao/extintor/" + extintor + "/posicao").with(comoPerfil(perfil))
				.contentType(MediaType.APPLICATION_JSON).content("{\"posicao_x\": 0.5, \"posicao_y\": 0.5}"))
				.andExpect(status().isForbidden());
	}

	private ResultActions marcar(String x, String y) throws Exception {
		return mockMvc.perform(put("/api/v1/inspecao/extintor/" + extintor + "/posicao")
				.with(comoPerfil(Perfil.INSPETOR)).contentType(MediaType.APPLICATION_JSON)
				.content("{\"posicao_x\": " + x + ", \"posicao_y\": " + y + "}"));
	}

	private ResultActions contexto() throws Exception {
		return mockMvc.perform(get("/api/v1/inspecao/extintor/" + extintor).with(comoPerfil(Perfil.INSPETOR)))
				.andExpect(status().isOk());
	}

	private void enviarPlanta() throws Exception {
		mockMvc.perform(multipart(HttpMethod.PUT, "/api/v1/planta-baixa")
				.file(new MockMultipartFile("arquivo", "planta.png", "image/png", Imagens.png(Color.WHITE)))
				.with(comoPerfil(Perfil.ADMIN))).andExpect(status().isNoContent());
	}

	private String criarExtintor() throws Exception {
		String corpo = """
				{"cod_extintor": "PP-%s", "tipo_agente": "agua", "capacidade": "10 L", "data_fabricacao": "%s",
				 "data_ultima_inspecao": "%s", "localizacao": "Bloco P"}
				""".formatted(UUID.randomUUID().toString().substring(0, 8), LocalDate.now().minusMonths(6),
				LocalDate.now());
		return JsonPath.read(mockMvc.perform(post("/api/v1/extintores").with(comoPerfil(Perfil.GESTOR))
						.contentType(MediaType.APPLICATION_JSON).content(corpo))
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id_extintor");
	}
}
