package com.trabalho_pratico.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.trabalho_pratico.backend.model.ParecerFinanceiro;

public record AvaliarPedidoRequest(
		@NotNull ParecerFinanceiro parecer,
		@NotBlank @Size(max = 500) String justificativa) {
}
