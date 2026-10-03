package com.demo.sipe.autenticacao.adapter.in.web;

import jakarta.validation.constraints.NotBlank;

record RefreshRequisicao(@NotBlank String refreshToken) {
}
