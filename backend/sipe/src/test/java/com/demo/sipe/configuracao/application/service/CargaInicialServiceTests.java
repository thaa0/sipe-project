package com.demo.sipe.configuracao.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.demo.sipe.configuracao.application.port.out.AdminInicialPort;
import com.demo.sipe.configuracao.application.port.out.ConfiguracaoRepositoryPort;
import com.demo.sipe.configuracao.application.port.out.DadosAdminInicial;
import com.demo.sipe.configuracao.application.port.out.DadosConfiguracaoInicial;
import com.demo.sipe.configuracao.application.port.out.FonteCargaInicialPort;
import com.demo.sipe.configuracao.application.port.out.FonteCargaInicialPort.ValoresCargaInicial;
import com.demo.sipe.configuracao.domain.model.Configuracao;

class CargaInicialServiceTests {

	private final AdminInicialPort adminInicial = mock(AdminInicialPort.class);
	private final ConfiguracaoRepositoryPort configuracaoRepository = mock(ConfiguracaoRepositoryPort.class);
	private final FonteCargaInicialPort fonte = mock(FonteCargaInicialPort.class);
	private final CargaInicialService servico = new CargaInicialService(adminInicial, configuracaoRepository, fonte,
			Clock.fixed(Instant.parse("2026-10-02T12:00:00Z"), ZoneOffset.UTC));

	private final DadosAdminInicial admin = new DadosAdminInicial("Admin", "admin@ifba.edu.br", "senha");
	private final DadosConfiguracaoInicial configuracao = new DadosConfiguracaoInicial(30, 15);

	@Test
	void bancoVazioCriaAdminEConfiguracao() {
		when(fonte.ler(true, true)).thenReturn(new ValoresCargaInicial(admin, configuracao));

		servico.executar();

		verify(adminInicial).criarAdmin(admin);
		ArgumentCaptor<Configuracao> salva = ArgumentCaptor.forClass(Configuracao.class);
		verify(configuracaoRepository).salvar(salva.capture());
		assertThat(salva.getValue().getFrequenciaInspecaoDias()).isEqualTo(30);
		assertThat(salva.getValue().getDiasAntecedenciaAlerta()).isEqualTo(15);
	}

	@Test
	void tudoJaExistenteNaoLeVariaveisNemCria() {
		when(adminInicial.existeAdmin()).thenReturn(true);
		when(configuracaoRepository.existe()).thenReturn(true);

		servico.executar();

		verify(fonte, never()).ler(anyBoolean(), anyBoolean());
		verify(adminInicial, never()).criarAdmin(any());
		verify(configuracaoRepository, never()).salvar(any());
	}

	@Test
	void comAdminExistentePedeSoOsValoresDaConfiguracao() {
		when(adminInicial.existeAdmin()).thenReturn(true);
		when(fonte.ler(false, true)).thenReturn(new ValoresCargaInicial(null, configuracao));

		servico.executar();

		verify(fonte).ler(false, true);
		verify(adminInicial, never()).criarAdmin(any());
		verify(configuracaoRepository).salvar(any());
	}
}
