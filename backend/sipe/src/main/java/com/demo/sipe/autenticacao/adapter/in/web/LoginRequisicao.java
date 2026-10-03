package com.demo.sipe.autenticacao.adapter.in.web;

import jakarta.validation.constraints.NotBlank;

record LoginRequisicao(@NotBlank String email, @NotBlank String senha) {
}
