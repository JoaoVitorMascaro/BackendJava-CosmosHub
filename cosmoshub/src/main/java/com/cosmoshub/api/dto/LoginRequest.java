package com.cosmoshub.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(

        @NotBlank(message = "E-mail é obrigatório")
        @Email(message = "E-mail inválido")
        String cadastro,

        @NotBlank(message = "Senha é obrigatória")
        String senha
) {
}