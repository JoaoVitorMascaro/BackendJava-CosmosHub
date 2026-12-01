package com.cosmoshub.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PublicacaoRequest(
        @NotNull(message = "cadastroId é obrigatório") Long cadastroId,
        @NotBlank(message = "Título é obrigatório")
        @Size(max = 150, message = "Título deve ter no máximo 150 caracteres") String titulo,
        @NotBlank(message = "Conteúdo é obrigatório") String conteudo
) {
}