package com.cosmoshub.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AlterarSenhaRequest(
        @NotBlank(message = "Senha atual é obrigatória") String senhaAtual,
        @NotBlank @Size(min = 6, message = "A senha deve ter no mínimo 6 caracteres") String novaSenha
) {
}