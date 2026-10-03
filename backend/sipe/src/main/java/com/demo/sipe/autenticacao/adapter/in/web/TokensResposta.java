package com.demo.sipe.autenticacao.adapter.in.web;

import com.demo.sipe.autenticacao.domain.model.ParTokens;

record TokensResposta(String accessToken, String refreshToken) {

    static TokensResposta de(ParTokens tokens) {
        return new TokensResposta(tokens.accessToken(), tokens.refreshToken());
    }
}
