package com.demo.sipe.configuracao.adapter.in.web;

import static com.demo.sipe.SegurancaTeste.comoPerfil;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.awt.Color;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.Arrays;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.demo.sipe.Imagens;
import com.demo.sipe.TesteIntegracao;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;
import com.jayway.jsonpath.JsonPath;

@TesteIntegracao
class PlantaBaixaControllerTests {

	private static final String URL = "/api/v1/planta-baixa";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void adminEnviaPngQueOGestorConsultaEJpegSubstitui() throws Exception {
		byte[] png = Imagens.png(Color.GREEN);
		enviar(Perfil.ADMIN, "planta.png", png).andExpect(status().isNoContent());

		byte[] lida = mockMvc.perform(get(URL).with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isOk())
				.andExpect(content().contentType("image/png"))
				.andReturn().getResponse().getContentAsByteArray();
		assertThat(lida).isEqualTo(png);
		OffsetDateTime primeira = atualizadoEm();

		byte[] jpeg = Imagens.jpeg(Color.ORANGE);
		enviar(Perfil.ADMIN, "planta-nova.jpg", jpeg).andExpect(status().isNoContent());

		mockMvc.perform(get(URL).with(comoPerfil(Perfil.ADMIN)))
				.andExpect(content().contentType("image/jpeg"))
				.andExpect(content().bytes(jpeg));
		mockMvc.perform(get(URL + "/metadados").with(comoPerfil(Perfil.GESTOR)))
				.andExpect(jsonPath("$.tipo_mime").value("image/jpeg"))
				.andExpect(jsonPath("$.tamanho_bytes").value(jpeg.length));
		assertThat(atualizadoEm()).isAfter(primeira);
	}

	@Test
	void formatoEValidadoPeloConteudo() throws Exception {
		enviar(Perfil.ADMIN, "planta.pdf", "%PDF-1.7 conteúdo".getBytes(StandardCharsets.US_ASCII))
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.codigo").value("FORMATO_INVALIDO"));
		enviar(Perfil.ADMIN, "disfarcado.png", "não sou imagem".getBytes(StandardCharsets.UTF_8))
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.codigo").value("FORMATO_INVALIDO"));
		enviar(Perfil.ADMIN, "sem-extensao", Imagens.png(Color.BLACK)).andExpect(status().isNoContent());
	}

	@Test
	void tamanhoAcimaDoLimiteConfigurado() throws Exception {
		byte[] grande = Arrays.copyOf(Imagens.png(Color.WHITE), 16 * 1024 * 1024);

		enviar(Perfil.ADMIN, "enorme.png", grande)
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.codigo").value("ARQUIVO_MUITO_GRANDE"));
	}

	@Test
	void semPlantaRetorna404() throws Exception {
		jdbcTemplate.update("delete from planta_baixa");

		mockMvc.perform(get(URL).with(comoPerfil(Perfil.GESTOR)))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.codigo").value("PLANTA_NAO_ENCONTRADA"));
		mockMvc.perform(get(URL + "/metadados").with(comoPerfil(Perfil.ADMIN))).andExpect(status().isNotFound());
	}

	@Test
	void permissoes() throws Exception {
		enviar(Perfil.GESTOR, "planta.png", Imagens.png(Color.RED)).andExpect(status().isForbidden());
		// SIPE-31: o Inspetor vê a planta (para marcar o ponto de extintor sem posição), mas não envia.
		enviar(Perfil.INSPETOR, "planta.png", Imagens.png(Color.RED)).andExpect(status().isForbidden());
		mockMvc.perform(get(URL)).andExpect(status().isUnauthorized());
		mockMvc.perform(multipart(HttpMethod.PUT, URL).with(comoPerfil(Perfil.ADMIN)))
				.andExpect(status().isBadRequest());
	}

	private ResultActions enviar(Perfil perfil, String nome, byte[] conteudo) throws Exception {
		return mockMvc.perform(multipart(HttpMethod.PUT, URL)
				.file(new MockMultipartFile("arquivo", nome, "application/octet-stream", conteudo))
				.with(comoPerfil(perfil)));
	}

	private OffsetDateTime atualizadoEm() throws Exception {
		return OffsetDateTime.parse(JsonPath.read(mockMvc.perform(get(URL + "/metadados").with(comoPerfil(Perfil.ADMIN)))
				.andReturn().getResponse().getContentAsString(), "$.atualizado_em"));
	}
}
