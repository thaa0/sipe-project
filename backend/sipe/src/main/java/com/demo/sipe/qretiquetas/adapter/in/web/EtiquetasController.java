package com.demo.sipe.qretiquetas.adapter.in.web;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.demo.sipe.compartilhado.domain.acesso.Permissao;
import com.demo.sipe.compartilhado.domain.acesso.RequerPermissao;
import com.demo.sipe.qretiquetas.application.port.in.GerarEtiquetasUseCase;

@RestController
@RequerPermissao(Permissao.GERAR_ETIQUETAS)
class EtiquetasController {

    record EtiquetasRequisicao(List<UUID> ids) {
    }

    private final GerarEtiquetasUseCase gerarEtiquetas;

    EtiquetasController(GerarEtiquetasUseCase gerarEtiquetas) {
        this.gerarEtiquetas = gerarEtiquetas;
    }

    /** Sem "produces": o tipo é definido na resposta, e os erros (JSON) continuam podendo ser devolvidos. */
    @PostMapping("/api/v1/extintores/etiquetas")
    ResponseEntity<byte[]> gerar(@RequestBody EtiquetasRequisicao requisicao) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("etiquetas-extintores.pdf").build().toString())
                .body(gerarEtiquetas.gerarPdf(requisicao.ids()));
    }
}
