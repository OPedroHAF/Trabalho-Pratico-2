package com.trabalho_pratico.backend.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CriarPedidoRequest(
		@NotBlank String automovelId,
		@NotNull LocalDate dataInicio,
		@NotNull LocalDate dataFim) {
}
