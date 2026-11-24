package com.cosmoshub.api.dto;

import java.time.LocalDateTime;

public record LoginInfoResponse(Long cadastroId, LocalDateTime dataAlteracao) {
}