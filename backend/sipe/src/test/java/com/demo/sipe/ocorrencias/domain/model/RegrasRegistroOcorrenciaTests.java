package com.demo.sipe.ocorrencias.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.ocorrencias.domain.exception.DadosOcorrenciaInvalidosException;
import com.demo.sipe.ocorrencias.domain.model.TipoOcorrencia.EfeitoNoExtintor;

class RegrasRegistroOcorrenciaTests {

	@Test
	void converteDadosValidos() {
		String id = UUID.randomUUID().toString();
		DadosOcorrencia dados = RegrasRegistroOcorrencia.converter(
				new DadosBrutosOcorrencia(id, "uso_emergencial", "  Usado no princípio de incêndio "));

		assertThat(dados.extintorId()).hasToString(id);
		assertThat(dados.tipo()).isEqualTo(TipoOcorrencia.USO_EMERGENCIAL);
		assertThat(dados.descricao()).isEqualTo("Usado no princípio de incêndio");
	}

	@Test
	void devolveTodosOsProblemas() {
		var erro = catchThrowableOfType(DadosOcorrenciaInvalidosException.class,
				() -> RegrasRegistroOcorrencia.converter(new DadosBrutosOcorrencia("x", "quebrado", "  ")));

		assertThat(erro.getCodigo()).isEqualTo("DADOS_INVALIDOS");
		assertThat(erro.getDetalhes()).extracting(DetalheErro::campo)
				.containsExactlyInAnyOrder("extintor_id", "tipo", "descricao");
	}

	@Test
	void descricaoTemLimite() {
		var erro = catchThrowableOfType(DadosOcorrenciaInvalidosException.class,
				() -> RegrasRegistroOcorrencia.converter(new DadosBrutosOcorrencia(UUID.randomUUID().toString(),
						"dano", "x".repeat(RegrasRegistroOcorrencia.TAMANHO_MAXIMO_DESCRICAO + 1))));

		assertThat(erro.getDetalhes()).extracting(DetalheErro::campo).containsExactly("descricao");
	}

	@Test
	void efeitoDeCadaTipoNoExtintor() {
		assertThat(TipoOcorrencia.USO_EMERGENCIAL.getEfeito()).isEqualTo(EfeitoNoExtintor.PENDENTE_RECARGA);
		assertThat(TipoOcorrencia.EXTRAVIO_FURTO.getEfeito()).isEqualTo(EfeitoNoExtintor.DESATIVAR);
		assertThat(TipoOcorrencia.DANO.getEfeito()).isEqualTo(EfeitoNoExtintor.NENHUM);
		assertThat(TipoOcorrencia.OUTRO.getEfeito()).isEqualTo(EfeitoNoExtintor.NENHUM);
	}
}
