package com.demo.sipe.configuracao.adapter.in.web;

import static com.demo.sipe.SegurancaTeste.comoPerfil;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.demo.sipe.TesteIntegracao;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;

@TesteIntegracao
class RegrasVencimentoControllerTests {

	private static final String URL = "/api/v1/regras-vencimento";

	@Autowired
	private MockMvc mockMvc;

	@Test
	void migrationCarregaOsTresTiposComOsPrazosDaNorma() throws Exception {
		mockMvc.perform(get(URL).with(comoPerfil(Perfil.ADMIN)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(3))
				.andExpect(jsonPath("$[0].tipo_agente").value("po_quimico"))
				.andExpect(jsonPath("$[0].prazo_recarga_meses").value(12))
				.andExpect(jsonPath("$[0].prazo_teste_hidrostatico_meses").value(60))
				.andExpect(jsonPath("$[1].tipo_agente").value("agua"))
				.andExpect(jsonPath("$[1].prazo_recarga_meses").value(12))
				.andExpect(jsonPath("$[2].tipo_agente").value("co2"))
				.andExpect(jsonPath("$[2].prazo_teste_hidrostatico_meses").value(60))
				.andExpect(jsonPath("$[0].id_regra").isString());
	}

	@Test
	void adminAlteraRecargaDoCo2EOValorPassaAValer() throws Exception {
		try {
			salvar(Perfil.ADMIN, "co2", "{\"prazo_recarga_meses\": 4, \"prazo_teste_hidrostatico_meses\": 60}")
					.andExpect(status().isOk())
					.andExpect(jsonPath("$.tipo_agente").value("co2"))
					.andExpect(jsonPath("$.prazo_recarga_meses").value(4));

			mockMvc.perform(get(URL).with(comoPerfil(Perfil.GESTOR)))
					.andExpect(jsonPath("$[2].prazo_recarga_meses").value(4));
		} finally {
			salvar(Perfil.ADMIN, "co2", "{\"prazo_recarga_meses\": 6, \"prazo_teste_hidrostatico_meses\": 60}")
					.andExpect(status().isOk());
		}
	}

	@Test
	void gestorConsultaMasNaoEdita() throws Exception {
		mockMvc.perform(get(URL).with(comoPerfil(Perfil.GESTOR))).andExpect(status().isOk());
		salvar(Perfil.GESTOR, "co2", "{\"prazo_recarga_meses\": 4, \"prazo_teste_hidrostatico_meses\": 60}")
				.andExpect(status().isForbidden());
	}

	@Test
	void inspetorNaoConsulta() throws Exception {
		mockMvc.perform(get(URL).with(comoPerfil(Perfil.INSPETOR))).andExpect(status().isForbidden());
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"{\"prazo_recarga_meses\": 0, \"prazo_teste_hidrostatico_meses\": 60}",
			"{\"prazo_recarga_meses\": 12, \"prazo_teste_hidrostatico_meses\": -5}",
			"{\"prazo_recarga_meses\": \"doze\", \"prazo_teste_hidrostatico_meses\": 60}",
			"{\"prazo_recarga_meses\": 1.5, \"prazo_teste_hidrostatico_meses\": 60}",
			"{\"prazo_recarga_meses\": 12}" })
	void prazoInvalidoOuAusenteRetorna422(String corpo) throws Exception {
		salvar(Perfil.ADMIN, "agua", corpo)
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.codigo").value("REGRA_INVALIDA"))
				.andExpect(jsonPath("$.detalhes[0].campo").isString());
	}

	@Test
	void tipoDesconhecidoRetorna404() throws Exception {
		salvar(Perfil.ADMIN, "espuma", "{\"prazo_recarga_meses\": 12, \"prazo_teste_hidrostatico_meses\": 60}")
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.codigo").value("TIPO_AGENTE_NAO_ENCONTRADO"));
	}

	@Test
	void semTokenRetorna401() throws Exception {
		mockMvc.perform(get(URL)).andExpect(status().isUnauthorized());
	}

	private ResultActions salvar(Perfil perfil, String tipo, String corpo) throws Exception {
		return mockMvc.perform(put(URL + "/" + tipo).with(comoPerfil(perfil))
				.contentType(MediaType.APPLICATION_JSON).content(corpo));
	}
}
