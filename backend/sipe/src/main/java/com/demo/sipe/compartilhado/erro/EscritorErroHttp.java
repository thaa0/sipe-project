package com.demo.sipe.compartilhado.erro;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.json.JsonMapper;

/**
 * Escreve o erro padrão diretamente na resposta, para uso em filtros (fora do alcance do @RestControllerAdvice).
 */
@Component
public class EscritorErroHttp {

    private final JsonMapper jsonMapper;

    public EscritorErroHttp(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    public void escrever(HttpServletResponse resposta, HttpStatus status, ErroResposta corpo) throws IOException {
        resposta.setStatus(status.value());
        resposta.setCharacterEncoding("UTF-8");
        resposta.setContentType(MediaType.APPLICATION_JSON_VALUE);
        jsonMapper.writeValue(resposta.getOutputStream(), corpo);
    }
}
