package com.cosmoshub.api.dto;

import jakarta.validation.constraints.NotNull;

public record CurtidaRequest(
        @NotNull(message = "cadastroId é obrigatório") Long cadastroId
) {
}