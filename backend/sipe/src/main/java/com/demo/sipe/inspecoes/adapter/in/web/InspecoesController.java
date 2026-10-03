package com.demo.sipe.inspecoes.adapter.in.web;

import java.io.IOException;
import java.time.Duration;
import java.util.UUID;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
import com.demo.sipe.compartilhado.domain.foto.FotoJpeg;
import com.demo.sipe.inspecoes.application.port.in.ConsultarInspecoesUseCase;
import com.demo.sipe.inspecoes.application.port.in.RegistrarInspecaoUseCase;
import com.demo.sipe.inspecoes.application.port.in.SincronizarInspecaoUseCase;
import com.demo.sipe.inspecoes.domain.model.ResultadoSincronizacao;
import com.demo.sipe.inspecoes.domain.exception.DadosInspecaoInvalidosException;
import com.demo.sipe.inspecoes.domain.model.Inspecao;

import com.fasterxml.jackson.annotation.JsonInclude;

import tools.jackson.databind.json.JsonMapper;

/**
 * Registro (SIPE-21, Inspetor) e consulta (SIPE-22, Gestor e Inspetor) de inspeções. Inspeções são imutáveis:
 * não há PUT, PATCH nem DELETE.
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

    /** {@code id_inspecao} quando registrada; {@code motivo} (inexistente | desativado) quando não. */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    record SincronizacaoResposta(String resultado, UUID idInspecao, String motivo) {

        static SincronizacaoResposta de(ResultadoSincronizacao resultado) {
            return resultado.foiRegistrada() ? new SincronizacaoResposta("registrada", resultado.idInspecao(), null)
                    : new SincronizacaoResposta("nao_registrada", null, resultado.motivo().getCodigo());
        }
    }

    private final RegistrarInspecaoUseCase registrarInspecao;
    private final SincronizarInspecaoUseCase sincronizarInspecao;
    private final ConsultarInspecoesUseCase consultarInspecoes;
    private final JsonMapper jsonMapper;

    InspecoesController(RegistrarInspecaoUseCase registrarInspecao, SincronizarInspecaoUseCase sincronizarInspecao,
            ConsultarInspecoesUseCase consultarInspecoes, JsonMapper jsonMapper) {
        this.registrarInspecao = registrarInspecao;
        this.sincronizarInspecao = sincronizarInspecao;
        this.consultarInspecoes = consultarInspecoes;
        this.jsonMapper = jsonMapper;
    }

    /**
     * Pendência offline (SIPE-24). 201 registrada; 200 não registrada (o Gestor foi avisado por e-mail); 422 dados;
     * 503 se o aviso não pôde ser enviado (o aparelho mantém a pendência).
     */
    @PostMapping(path = "/sincronizacao", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<SincronizacaoResposta> sincronizar(@RequestPart("dados") String dados,
            @RequestPart(name = "foto", required = false) MultipartFile foto,
            @AuthenticationPrincipal UsuarioAutenticado usuario) throws IOException {
        var requisicao = ParteJson.ler(jsonMapper, dados, DadosSincronizacaoRequisicao.class,
                DadosInspecaoInvalidosException::new);
        ResultadoSincronizacao resultado = sincronizarInspecao.sincronizar(usuario.idUsuario(),
                requisicao.paraDados(), foto == null ? null : foto.getBytes());
        return ResponseEntity.status(resultado.foiRegistrada() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(SincronizacaoResposta.de(resultado));
    }

    @GetMapping("/{idInspecao}")
    @RequerPermissao(Permissao.CONSULTAR_INSPECOES)
    DetalheInspecaoResposta detalhar(@PathVariable UUID idInspecao) {
        return DetalheInspecaoResposta.de(consultarInspecoes.detalhar(idInspecao));
    }

    /** A foto de uma inspeção nunca muda: o navegador pode guardá-la em cache. */
    @GetMapping("/{idInspecao}/foto")
    @RequerPermissao(Permissao.CONSULTAR_INSPECOES)
    ResponseEntity<byte[]> foto(@PathVariable UUID idInspecao) {
        FotoJpeg foto = consultarInspecoes.foto(idInspecao);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(Duration.ofDays(1)).cachePrivate())
                .contentType(MediaType.IMAGE_JPEG)
                .body(foto.getConteudo());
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
        return ParteJson.ler(jsonMapper, dados, DadosInspecaoRequisicao.class, DadosInspecaoInvalidosException::new);
    }
}
