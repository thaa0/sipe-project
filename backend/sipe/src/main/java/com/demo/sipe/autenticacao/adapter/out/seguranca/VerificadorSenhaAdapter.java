package com.demo.sipe.autenticacao.adapter.out.seguranca;

import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.demo.sipe.autenticacao.application.port.out.VerificadorSenhaPort;

@Component
class VerificadorSenhaAdapter implements VerificadorSenhaPort {

    private final PasswordEncoder passwordEncoder;
    private final String hashFicticio;

    VerificadorSenhaAdapter(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
        this.hashFicticio = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    @Override
    public boolean confere(String senha, String senhaHash) {
        boolean confere = passwordEncoder.matches(senha, senhaHash == null ? hashFicticio : senhaHash);
        return senhaHash != null && confere;
    }
}
