package com.demo.sipe.compartilhado.domain.acesso;

import static com.demo.sipe.compartilhado.domain.acesso.Perfil.ADMIN;
import static com.demo.sipe.compartilhado.domain.acesso.Perfil.GESTOR;
import static com.demo.sipe.compartilhado.domain.acesso.Perfil.INSPETOR;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.demo.sipe.compartilhado.domain.acesso.Perfil;

/**
 * A matriz do código deve ser exatamente a da Fonte da Verdade §2 (perfis independentes, sem herança).
 */
class PermissaoTests {

	private static final Map<Permissao, Set<Perfil>> MATRIZ_ESPERADA = Map.ofEntries(
			Map.entry(Permissao.CONFIGURAR_INSTANCIA, EnumSet.of(ADMIN)),
			Map.entry(Permissao.GERENCIAR_REGRAS_VENCIMENTO, EnumSet.of(ADMIN)),
			Map.entry(Permissao.ENVIAR_PLANTA_BAIXA, EnumSet.of(ADMIN)),
			Map.entry(Permissao.GERENCIAR_GESTORES, EnumSet.of(ADMIN)),
			Map.entry(Permissao.CONSULTAR_REGRAS_VENCIMENTO, EnumSet.of(ADMIN, GESTOR)),
			Map.entry(Permissao.CONSULTAR_PLANTA_BAIXA, EnumSet.of(ADMIN, GESTOR, INSPETOR)),
			Map.entry(Permissao.GERENCIAR_CHECKLIST, EnumSet.of(ADMIN, GESTOR)),
			Map.entry(Permissao.GERENCIAR_INSPETORES, EnumSet.of(GESTOR)),
			Map.entry(Permissao.GERENCIAR_EXTINTORES, EnumSet.of(GESTOR)),
			Map.entry(Permissao.POSICIONAR_EXTINTOR_PLANTA, EnumSet.of(GESTOR)),
			Map.entry(Permissao.GERAR_ETIQUETAS, EnumSet.of(GESTOR)),
			Map.entry(Permissao.CONSULTAR_CHECKLIST, EnumSet.of(ADMIN, GESTOR, INSPETOR)),
			Map.entry(Permissao.ABRIR_OCORRENCIA, EnumSet.of(GESTOR, INSPETOR)),
			Map.entry(Permissao.CONSULTAR_INSPECOES, EnumSet.of(GESTOR, INSPETOR)),
			Map.entry(Permissao.CONSULTAR_EXTINTOR, EnumSet.of(GESTOR, INSPETOR)),
			Map.entry(Permissao.REGISTRAR_INSPECAO, EnumSet.of(INSPETOR)),
			Map.entry(Permissao.MARCAR_PONTO_EXTINTOR_SEM_POSICAO, EnumSet.of(INSPETOR)));

	@Test
	void matrizCorrespondeAFonteDaVerdade() {
		assertThat(Permissao.values()).hasSize(MATRIZ_ESPERADA.size());
		for (Permissao permissao : Permissao.values()) {
			for (Perfil perfil : Perfil.values()) {
				assertThat(permissao.permite(perfil))
						.as("%s para %s", permissao, perfil)
						.isEqualTo(MATRIZ_ESPERADA.get(permissao).contains(perfil));
			}
		}
	}

	@Test
	void semHerancaAdminNaoRegistraInspecaoNemCadastraInspetor() {
		assertThat(Permissao.REGISTRAR_INSPECAO.permite(ADMIN)).isFalse();
		assertThat(Permissao.GERENCIAR_INSPETORES.permite(ADMIN)).isFalse();
		assertThat(Permissao.ABRIR_OCORRENCIA.permite(ADMIN)).isFalse();
	}

	@Test
	void perfilNuloNuncaTemPermissao() {
		assertThat(Permissao.CONFIGURAR_INSTANCIA.permite(null)).isFalse();
	}
}
