package com.demo.sipe.usuarios.adapter.out.seguranca;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.demo.sipe.usuarios.application.port.out.CodificadorSenhaPort;

@Component
class CodificadorSenhaAdapter implements CodificadorSenhaPort {

    private final PasswordEncoder passwordEncoder;

    CodificadorSenhaAdapter(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public String codificar(String senha) {
        return passwordEncoder.encode(senha);
    }
}
