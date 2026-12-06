package com.trabalho_pratico.backend.model;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record Rendimento(
		@NotBlank String entidadeEmpregadora,
		@NotNull @PositiveOrZero BigDecimal valorRendimento) {
}
