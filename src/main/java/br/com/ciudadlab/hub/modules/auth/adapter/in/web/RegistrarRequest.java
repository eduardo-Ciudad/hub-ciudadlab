package br.com.ciudadlab.hub.modules.auth.adapter.in.web;

import jakarta.validation.constraints.NotBlank;

public record RegistrarRequest(
        @NotBlank(message = "Nome é obrigatório") String nome,
        @NotBlank(message = "E-mail é obrigatório") String email,
        @NotBlank(message = "Senha é obrigatória") String senha) {
}
