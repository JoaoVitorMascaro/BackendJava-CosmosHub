package com.cosmoshub.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CadastroUpdateRequest(
        @NotBlank String nome,
        @NotBlank String cpf,
        String ra,
        String endereco,
        String telefone,
        @NotBlank @Email String email,
        @NotBlank String tipoUsuario
) {
}