package com.demo.sipe.autenticacao.adapter.out.jwt;

/**
 * Tipo do JWT, gravado na claim {@code tipo} para impedir o uso de um refresh token como access token e vice-versa.
 */
enum TipoToken {

    ACCESS("access"),
    REFRESH("refresh");

    private final String claim;

    TipoToken(String claim) {
        this.claim = claim;
    }

    String getClaim() {
        return claim;
    }
}
