package com.cosmoshub.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record StatusPublicacaoRequest(
        @NotNull(message = "aprovadoPor é obrigatório") Long aprovadoPor,
        @NotBlank
        @Pattern(regexp = "Aprovado|Rejeitado",
                message = "Status deve ser Aprovado ou Rejeitado") String status
) {
}