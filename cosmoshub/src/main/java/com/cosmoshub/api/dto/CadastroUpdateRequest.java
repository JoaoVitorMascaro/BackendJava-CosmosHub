package com.cosmoshub.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CadastroUpdateRequest(
        @NotBlank String nome,
        @NotBlank String cpf,
        @Size(min = 6, max = 8, message = "RA deve ter entre 6 e 8 caracteres") String ra,
        String endereco,
        String telefone,
        @NotBlank @Email String email,
        @NotBlank
        @Pattern(regexp = "Aluno|Professor|Administrador",
                message = "Tipo de usuário deve ser Aluno, Professor ou Administrador")
        String tipoUsuario
) {
}