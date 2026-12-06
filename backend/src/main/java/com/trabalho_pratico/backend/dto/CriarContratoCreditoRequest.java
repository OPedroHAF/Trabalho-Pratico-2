package com.trabalho_pratico.backend.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CriarContratoCreditoRequest(
		@NotBlank String pedidoId,
		@NotNull @Positive BigDecimal valorFinanciado,
		@NotNull @Positive Integer prazoMeses) {
}
