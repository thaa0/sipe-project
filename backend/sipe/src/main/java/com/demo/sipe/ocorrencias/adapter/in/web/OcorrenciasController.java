package com.demo.sipe.ocorrencias.adapter.in.web;

import java.io.IOException;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.demo.sipe.compartilhado.adapter.in.web.ParteJson;
import com.demo.sipe.compartilhado.domain.acesso.Permissao;
import com.demo.sipe.compartilhado.domain.acesso.RequerPermissao;
import com.demo.sipe.compartilhado.domain.acesso.UsuarioAutenticado;
import com.demo.sipe.ocorrencias.application.port.in.RegistrarOcorrenciaUseCase;
import com.demo.sipe.ocorrencias.domain.exception.DadosOcorrenciaInvalidosException;
import com.demo.sipe.ocorrencias.domain.model.DadosBrutosOcorrencia;

import tools.jackson.databind.json.JsonMapper;

/**
 * Registro de ocorrência (SIPE-26), por Gestor ou Inspetor. Só funciona online.
 */
@RestController
@RequestMapping("/api/v1/ocorrencias")
@RequerPermissao(Permissao.ABRIR_OCORRENCIA)
class OcorrenciasController {

    /** Campos como texto: a validação é do domínio, que devolve 422 por campo. */
    record DadosOcorrenciaRequisicao(String extintorId, String tipo, String descricao) {
    }

    record OcorrenciaRegistradaResposta(UUID idOcorrencia) {
    }

    private final RegistrarOcorrenciaUseCase registrarOcorrencia;
    private final JsonMapper jsonMapper;

    OcorrenciasController(RegistrarOcorrenciaUseCase registrarOcorrencia, JsonMapper jsonMapper) {
        this.registrarOcorrencia = registrarOcorrencia;
        this.jsonMapper = jsonMapper;
    }

    /** Parte {@code dados}: JSON {@code { extintor_id, tipo, descricao }}; parte {@code foto}: JPEG opcional até 1 MB. */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    OcorrenciaRegistradaResposta registrar(@RequestPart("dados") String dados,
            @RequestPart(name = "foto", required = false) MultipartFile foto,
            @AuthenticationPrincipal UsuarioAutenticado usuario) throws IOException {
        var requisicao = ParteJson.ler(jsonMapper, dados, DadosOcorrenciaRequisicao.class,
                DadosOcorrenciaInvalidosException::new);
        return new OcorrenciaRegistradaResposta(registrarOcorrencia.registrar(usuario.idUsuario(),
                new DadosBrutosOcorrencia(requisicao.extintorId(), requisicao.tipo(), requisicao.descricao()),
                foto == null ? null : foto.getBytes()).getId());
    }
}
