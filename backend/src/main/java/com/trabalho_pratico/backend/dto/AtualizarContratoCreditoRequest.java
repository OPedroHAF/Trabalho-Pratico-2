package com.trabalho_pratico.backend.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import com.trabalho_pratico.backend.model.SituacaoCredito;

public record AtualizarContratoCreditoRequest(
		@NotNull @Positive BigDecimal valorFinanciado,
		@NotNull @Positive Integer prazoMeses,
		@NotNull SituacaoCredito situacao) {
}
