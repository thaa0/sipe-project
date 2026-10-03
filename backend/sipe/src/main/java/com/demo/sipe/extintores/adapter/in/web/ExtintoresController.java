package com.demo.sipe.extintores.adapter.in.web;

import java.io.IOException;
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
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.demo.sipe.compartilhado.domain.acesso.Permissao;
import com.demo.sipe.compartilhado.domain.acesso.RequerPermissao;
import com.demo.sipe.extintores.application.port.in.CadastrarExtintorUseCase;
import com.demo.sipe.extintores.application.port.in.ConsultarExtintorUseCase;
import com.demo.sipe.extintores.application.port.in.DesativarExtintorUseCase;
import com.demo.sipe.extintores.application.port.in.EditarExtintorUseCase;
import com.demo.sipe.extintores.application.port.in.ImportarExtintoresUseCase;
import com.demo.sipe.extintores.domain.exception.ExtintorNaoEncontradoException;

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

    ExtintoresController(CadastrarExtintorUseCase cadastrarExtintor, ImportarExtintoresUseCase importarExtintores,
            EditarExtintorUseCase editarExtintor, ConsultarExtintorUseCase consultarExtintor,
            DesativarExtintorUseCase desativarExtintor) {
        this.cadastrarExtintor = cadastrarExtintor;
        this.importarExtintores = importarExtintores;
        this.editarExtintor = editarExtintor;
        this.consultarExtintor = consultarExtintor;
        this.desativarExtintor = desativarExtintor;
    }

    @GetMapping("/{idExtintor}")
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
}
