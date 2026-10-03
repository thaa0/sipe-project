package com.demo.sipe.compartilhado.adapter.in.web.erro;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.demo.sipe.compartilhado.domain.exception.DominioException;

/**
 * Converte exceções no formato de erro padrão da API.
 */
@RestControllerAdvice
public class ManipuladorGlobalExcecoes {

    private static final Logger log = LoggerFactory.getLogger(ManipuladorGlobalExcecoes.class);

    @ExceptionHandler(DominioException.class)
    ResponseEntity<ErroResposta> tratarDominio(DominioException ex) {
        return responder(StatusHttpDeExcecao.de(ex), ErroResposta.de(ex));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErroResposta> tratarValidacao(MethodArgumentNotValidException ex) {
        List<ErroResposta.Detalhe> detalhes = ex.getBindingResult().getFieldErrors().stream()
                .map(erro -> new ErroResposta.Detalhe(erro.getField(), erro.getDefaultMessage()))
                .toList();
        return responder(HttpStatus.BAD_REQUEST,
                new ErroResposta("DADOS_INVALIDOS", "Há campos inválidos na requisição.", detalhes));
    }

    @ExceptionHandler({ HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class, MissingServletRequestPartException.class,
            MultipartException.class })
    ResponseEntity<ErroResposta> tratarFormato(Exception ex) {
        return responder(HttpStatus.BAD_REQUEST,
                ErroResposta.de("REQUISICAO_INVALIDA", "A requisição está em formato inválido."));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    ResponseEntity<ErroResposta> tratarArquivoGrande(MaxUploadSizeExceededException ex) {
        return responder(HttpStatus.CONTENT_TOO_LARGE,
                ErroResposta.de("ARQUIVO_GRANDE_DEMAIS", "O arquivo enviado é grande demais."));
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    ResponseEntity<ErroResposta> tratarTipoMidia(HttpMediaTypeNotSupportedException ex) {
        return responder(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                ErroResposta.de("TIPO_MIDIA_NAO_SUPORTADO", "Tipo de conteúdo não suportado."));
    }

    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    ResponseEntity<ErroResposta> tratarTipoNaoAceito(HttpMediaTypeNotAcceptableException ex) {
        return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).contentType(MediaType.APPLICATION_JSON)
                .body(ErroResposta.de("TIPO_NAO_ACEITO", "O tipo de resposta pedido (Accept) não é oferecido."));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    ResponseEntity<ErroResposta> tratarMetodo(HttpRequestMethodNotSupportedException ex) {
        return responder(HttpStatus.METHOD_NOT_ALLOWED,
                ErroResposta.de("METODO_NAO_PERMITIDO", "Método HTTP não permitido para este recurso."));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    ResponseEntity<ErroResposta> tratarNaoEncontrado(NoResourceFoundException ex) {
        return responder(HttpStatus.NOT_FOUND, ErroResposta.de("NAO_ENCONTRADO", "Recurso não encontrado."));
    }

    // Lançadas pela segurança de método (@PreAuthorize) já dentro do controller.
    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<ErroResposta> tratarNaoAutenticado(AuthenticationException ex) {
        return responder(HttpStatus.UNAUTHORIZED, ErroResposta.de("NAO_AUTENTICADO", "Autenticação necessária."));
    }

    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<ErroResposta> tratarAcessoNegado(AccessDeniedException ex) {
        return responder(HttpStatus.FORBIDDEN,
                ErroResposta.de("ACESSO_NEGADO", "Você não tem permissão para acessar este recurso."));
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ErroResposta> tratarInesperado(Exception ex) {
        log.error("Erro não tratado", ex);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR,
                ErroResposta.de("ERRO_INTERNO", "Ocorreu um erro inesperado. Tente novamente mais tarde."));
    }

    private ResponseEntity<ErroResposta> responder(HttpStatus status, ErroResposta corpo) {
        return ResponseEntity.status(status).body(corpo);
    }
}
