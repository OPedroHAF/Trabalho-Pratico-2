package com.trabalho_pratico.backend.model;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AvaliacaoFinanceira(
		@NotBlank String agenteId,
		@NotNull LocalDateTime dataAnalise,
		@NotNull ParecerFinanceiro parecer,
		@NotBlank @Size(max = 500) String justificativa) {
}
