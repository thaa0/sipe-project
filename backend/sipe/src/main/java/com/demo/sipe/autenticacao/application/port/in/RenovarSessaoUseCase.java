package com.demo.sipe.autenticacao.application.port.in;

import com.demo.sipe.autenticacao.domain.model.ParTokens;

public interface RenovarSessaoUseCase {

    ParTokens renovar(String refreshToken);
}
