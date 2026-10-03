package com.demo.sipe.configuracao.adapter.in.web;

import java.io.IOException;
import java.time.OffsetDateTime;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.demo.sipe.compartilhado.domain.acesso.Permissao;
import com.demo.sipe.compartilhado.domain.acesso.RequerPermissao;
import com.demo.sipe.configuracao.application.port.in.ConsultarPlantaBaixaUseCase;
import com.demo.sipe.configuracao.application.port.in.EnviarPlantaBaixaUseCase;
import com.demo.sipe.configuracao.domain.exception.PlantaBaixaNaoEncontradaException;
import com.demo.sipe.configuracao.domain.model.PlantaBaixa;

@RestController
@RequestMapping("/api/v1/planta-baixa")
@RequerPermissao(Permissao.CONSULTAR_PLANTA_BAIXA)
class PlantaBaixaController {

    record MetadadosPlanta(String tipoMime, long tamanhoBytes, OffsetDateTime atualizadoEm) {
    }

    private final EnviarPlantaBaixaUseCase enviarPlanta;
    private final ConsultarPlantaBaixaUseCase consultarPlanta;

    PlantaBaixaController(EnviarPlantaBaixaUseCase enviarPlanta, ConsultarPlantaBaixaUseCase consultarPlanta) {
        this.enviarPlanta = enviarPlanta;
        this.consultarPlanta = consultarPlanta;
    }

    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @RequerPermissao(Permissao.ENVIAR_PLANTA_BAIXA)
    void enviar(@RequestPart("arquivo") MultipartFile arquivo) throws IOException {
        enviarPlanta.enviar(arquivo.getBytes());
    }

    /** A imagem pode ser substituída a qualquer momento: o navegador sempre revalida. */
    @GetMapping
    ResponseEntity<byte[]> imagem() {
        PlantaBaixa planta = consultarPlanta.consultar().orElseThrow(PlantaBaixaNaoEncontradaException::new);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noCache())
                .contentType(MediaType.parseMediaType(planta.getTipoMime()))
                .body(planta.getImagem());
    }

    /** Dados da planta sem a imagem: para a tela saber se existe e de quando é. */
    @GetMapping("/metadados")
    MetadadosPlanta metadados() {
        PlantaBaixa planta = consultarPlanta.consultar().orElseThrow(PlantaBaixaNaoEncontradaException::new);
        return new MetadadosPlanta(planta.getTipoMime(), planta.tamanhoBytes(), planta.getAtualizadoEm());
    }
}
