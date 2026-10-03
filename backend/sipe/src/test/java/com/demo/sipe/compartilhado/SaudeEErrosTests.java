package com.demo.sipe.compartilhado;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.demo.sipe.TestcontainersConfiguration;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class SaudeEErrosTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void saudeRetorna200SemAutenticacao() throws Exception {
		mockMvc.perform(get("/api/v1/saude"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("ok"));
	}

	@Test
	void rotaProtegidaSemAutenticacaoRetorna401NoFormatoPadrao() throws Exception {
		mockMvc.perform(get("/api/v1/extintores"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.codigo").value("NAO_AUTENTICADO"))
				.andExpect(jsonPath("$.mensagem").isNotEmpty())
				.andExpect(jsonPath("$.detalhes").isArray());
	}

	@Test
	@WithMockUser
	void rotaInexistenteRetorna404NoFormatoPadrao() throws Exception {
		mockMvc.perform(get("/api/v1/nao-existe"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.codigo").value("NAO_ENCONTRADO"))
				.andExpect(jsonPath("$.detalhes").isArray());
	}

	@Test
	@WithMockUser
	void metodoNaoPermitidoRetorna405NoFormatoPadrao() throws Exception {
		mockMvc.perform(post("/api/v1/saude"))
				.andExpect(status().isMethodNotAllowed())
				.andExpect(jsonPath("$.codigo").value("METODO_NAO_PERMITIDO"));
	}

}
