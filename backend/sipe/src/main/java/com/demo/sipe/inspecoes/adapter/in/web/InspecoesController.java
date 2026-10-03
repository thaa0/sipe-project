package com.demo.sipe.inspecoes.adapter.in.web;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.demo.sipe.compartilhado.domain.acesso.Permissao;
import com.demo.sipe.compartilhado.domain.acesso.RequerPermissao;
import com.demo.sipe.compartilhado.domain.acesso.UsuarioAutenticado;
import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.inspecoes.application.port.in.RegistrarInspecaoUseCase;
import com.demo.sipe.inspecoes.domain.exception.DadosInspecaoInvalidosException;
import com.demo.sipe.inspecoes.domain.model.Inspecao;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

/**
 * Registro de inspeção (SIPE-21). Inspeções são imutáveis: não há PUT, PATCH nem DELETE.
 */
@RestController
@RequestMapping("/api/v1/inspecoes")
@RequerPermissao(Permissao.REGISTRAR_INSPECAO)
class InspecoesController {

    record InspecaoRegistradaResposta(String idInspecao, String statusGeral) {

        static InspecaoRegistradaResposta de(Inspecao inspecao) {
            return new InspecaoRegistradaResposta(inspecao.getId().toString(),
                    inspecao.getStatusGeral().getCodigo());
        }
    }

    private final RegistrarInspecaoUseCase registrarInspecao;
    private final JsonMapper jsonMapper;

    InspecoesController(RegistrarInspecaoUseCase registrarInspecao, JsonMapper jsonMapper) {
        this.registrarInspecao = registrarInspecao;
        this.jsonMapper = jsonMapper;
    }

    /**
     * Parte {@code dados}: JSON da inspeção (aceito com qualquer Content-Type de parte); parte {@code foto}: JPEG
     * opcional de até 1 MB.
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    InspecaoRegistradaResposta registrar(@RequestPart("dados") String dados,
            @RequestPart(name = "foto", required = false) MultipartFile foto,
            @AuthenticationPrincipal UsuarioAutenticado usuario) throws IOException {
        return InspecaoRegistradaResposta.de(registrarInspecao.registrar(usuario.idUsuario(),
                ler(dados).paraDados(), foto == null ? null : foto.getBytes()));
    }

    private DadosInspecaoRequisicao ler(String dados) {
        try {
            DadosInspecaoRequisicao requisicao = jsonMapper.readValue(dados, DadosInspecaoRequisicao.class);
            if (requisicao == null) {
                throw new IllegalArgumentException();
            }
            return requisicao;
        } catch (JacksonException | IllegalArgumentException e) {
            throw new DadosInspecaoInvalidosException(
                    List.of(new DetalheErro("dados", "Os dados da inspeção não estão em JSON válido.")));
        }
    }
}
