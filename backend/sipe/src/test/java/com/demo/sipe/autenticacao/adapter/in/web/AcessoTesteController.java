package com.demo.sipe.autenticacao.adapter.in.web;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.demo.sipe.compartilhado.domain.acesso.Permissao;
import com.demo.sipe.compartilhado.domain.acesso.RequerPermissao;

/**
 * Controller só de teste: uma rota exclusiva de cada perfil e rotas compartilhadas. A permissão da classe vale
 * para o método sem anotação; a do método prevalece sobre a da classe.
 */
@RestController
@RequestMapping("/api/v1/teste-acesso")
@RequerPermissao(Permissao.CONFIGURAR_INSTANCIA)
class AcessoTesteController {

	@GetMapping("/admin")
	Map<String, String> admin() {
		return Map.of("rota", "admin");
	}

	@GetMapping("/gestor")
	@RequerPermissao(Permissao.GERENCIAR_INSPETORES)
	Map<String, String> gestor() {
		return Map.of("rota", "gestor");
	}

	@GetMapping("/inspetor")
	@RequerPermissao(Permissao.REGISTRAR_INSPECAO)
	Map<String, String> inspetor() {
		return Map.of("rota", "inspetor");
	}

	@GetMapping("/admin-gestor")
	@RequerPermissao(Permissao.GERENCIAR_CHECKLIST)
	Map<String, String> adminGestor() {
		return Map.of("rota", "admin-gestor");
	}

	@GetMapping("/gestor-inspetor")
	@RequerPermissao(Permissao.ABRIR_OCORRENCIA)
	Map<String, String> gestorInspetor() {
		return Map.of("rota", "gestor-inspetor");
	}
}
