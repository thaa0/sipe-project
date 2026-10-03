package com.demo.sipe.compartilhado.adapter.in.web.saude;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Verificação simples de disponibilidade da API (pública).
 */
@RestController
@RequestMapping("/api/v1/saude")
public class SaudeController {

    @GetMapping
    public Map<String, String> saude() {
        return Map.of("status", "ok");
    }
}
