package com.demo.sipe.extintores.adapter.in.web;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.demo.sipe.compartilhado.adapter.in.web.CamposJson;
import com.demo.sipe.compartilhado.domain.acesso.Permissao;
import com.demo.sipe.compartilhado.domain.acesso.RequerPermissao;
import com.demo.sipe.compartilhado.domain.paginacao.Paginacao;
import com.demo.sipe.configuracao.domain.model.TipoAgente;
import com.demo.sipe.extintores.application.port.in.CadastrarExtintorUseCase;
import com.demo.sipe.extintores.application.port.in.ConsultarExtintorUseCase;
import com.demo.sipe.extintores.application.port.in.DesativarExtintorUseCase;
import com.demo.sipe.extintores.application.port.in.EditarExtintorUseCase;
import com.demo.sipe.extintores.application.port.in.ImportarExtintoresUseCase;
import com.demo.sipe.extintores.application.port.in.ListarExtintoresUseCase;
import com.demo.sipe.extintores.application.port.in.PosicionarExtintorUseCase;
import com.demo.sipe.extintores.domain.exception.ExtintorNaoEncontradoException;
import com.demo.sipe.extintores.domain.exception.FiltroInvalidoException;
import com.demo.sipe.extintores.domain.exception.PosicaoInvalidaException;
import com.demo.sipe.extintores.domain.model.FiltroExtintores;
import com.demo.sipe.extintores.domain.model.SituacaoExtintor;

import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api/v1/extintores")
@RequerPermissao(Permissao.GERENCIAR_EXTINTORES)
class ExtintoresController {

    /** BOM para o Excel abrir o modelo como UTF-8 (acentos corretos). */
    private static final String BOM = "\uFEFF";

    private final CadastrarExtintorUseCase cadastrarExtintor;
    private final ImportarExtintoresUseCase importarExtintores;
    private final EditarExtintorUseCase editarExtintor;
    private final ConsultarExtintorUseCase consultarExtintor;
    private final DesativarExtintorUseCase desativarExtintor;
    private final ListarExtintoresUseCase listarExtintores;
    private final PosicionarExtintorUseCase posicionarExtintor;

    ExtintoresController(CadastrarExtintorUseCase cadastrarExtintor, ImportarExtintoresUseCase importarExtintores,
            EditarExtintorUseCase editarExtintor, ConsultarExtintorUseCase consultarExtintor,
            DesativarExtintorUseCase desativarExtintor, ListarExtintoresUseCase listarExtintores,
            PosicionarExtintorUseCase posicionarExtintor) {
        this.cadastrarExtintor = cadastrarExtintor;
        this.importarExtintores = importarExtintores;
        this.editarExtintor = editarExtintor;
        this.consultarExtintor = consultarExtintor;
        this.desativarExtintor = desativarExtintor;
        this.listarExtintores = listarExtintores;
        this.posicionarExtintor = posicionarExtintor;
    }

    /**
     * Lista paginada (page a partir de 1). Por padrão só ativos; {@code ativo=todos} inclui os desativados.
     */
    @GetMapping
    PaginaExtintoresResposta listar(@RequestParam(defaultValue = "true") String ativo,
            @RequestParam(required = false) String situacao,
            @RequestParam(name = "tipo_agente", required = false) String tipoAgente,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "" + Paginacao.TAMANHO_PADRAO) int size) {
        FiltroExtintores filtro = new FiltroExtintores(ativo(ativo), situacao(situacao), tipo(tipoAgente), q);
        return PaginaExtintoresResposta.de(listarExtintores.listar(filtro, new Paginacao(page, size)));
    }

    /** Leitura também para o Inspetor: resumo do extintor ao tocar nele na planta (SIPE-31). */
    @GetMapping("/{idExtintor}")
    @RequerPermissao(Permissao.CONSULTAR_EXTINTOR)
    ExtintorResposta consultar(@PathVariable UUID idExtintor) {
        return ExtintorResposta.de(consultarExtintor.buscarPorId(idExtintor)
                .orElseThrow(ExtintorNaoEncontradoException::new));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ExtintorResposta cadastrar(@RequestBody DadosExtintorRequisicao requisicao) {
        return ExtintorResposta.de(cadastrarExtintor.cadastrar(requisicao.paraDados()));
    }

    @PutMapping("/{idExtintor}")
    ExtintorResposta editar(@PathVariable UUID idExtintor, @RequestBody DadosExtintorRequisicao requisicao) {
        return ExtintorResposta.de(editarExtintor.editar(idExtintor, requisicao.paraDados()));
    }

    /** Posição relativa na planta (0 a 1). Marcar de novo substitui. */
    @PutMapping("/{idExtintor}/posicao")
    @RequerPermissao(Permissao.POSICIONAR_EXTINTOR_PLANTA)
    ExtintorResposta posicionar(@PathVariable UUID idExtintor, @RequestBody JsonNode corpo) {
        BigDecimal x = CamposJson.decimalObrigatorio(corpo, "posicao_x", PosicaoInvalidaException::doCampo);
        BigDecimal y = CamposJson.decimalObrigatorio(corpo, "posicao_y", PosicaoInvalidaException::doCampo);
        return ExtintorResposta.de(posicionarExtintor.posicionar(idExtintor, x, y));
    }

    /** Idempotente: desativar de novo devolve 200 com o mesmo extintor. */
    @PostMapping("/{idExtintor}/desativar")
    ExtintorResposta desativar(@PathVariable UUID idExtintor) {
        return ExtintorResposta.de(desativarExtintor.desativar(idExtintor));
    }

    @PostMapping(path = "/lote", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    Map<String, Integer> importar(@RequestPart("arquivo") MultipartFile arquivo) throws IOException {
        return Map.of("total_criados", importarExtintores.importar(arquivo.getBytes()));
    }

    @GetMapping("/lote/modelo")
    ResponseEntity<byte[]> modelo() {
        byte[] conteudo = (BOM + importarExtintores.modelo() + "\r\n").getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("modelo-extintores.csv").build().toString())
                .body(conteudo);
    }

    private static Boolean ativo(String valor) {
        return switch (valor) {
            case "true" -> true;
            case "false" -> false;
            case "todos" -> null;
            default -> throw new FiltroInvalidoException("ativo", "Use true, false ou todos.");
        };
    }

    private static SituacaoExtintor situacao(String codigo) {
        return codigo == null || codigo.isBlank() ? null : SituacaoExtintor.deCodigo(codigo).orElseThrow(
                () -> new FiltroInvalidoException("situacao", "Use em_dia, vencido ou pendente_recarga."));
    }

    private static TipoAgente tipo(String codigo) {
        return codigo == null || codigo.isBlank() ? null : TipoAgente.deCodigo(codigo).orElseThrow(
                () -> new FiltroInvalidoException("tipo_agente", "Use po_quimico, agua ou co2."));
    }
}
