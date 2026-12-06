package com.trabalho_pratico.backend.model;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "contratos_credito")
public record ContratoCredito(
		@Id String id,
		@NotNull String pedidoId,
		@NotNull String agenteBancoId,
		@NotNull @Positive BigDecimal valorFinanciado,
		@NotNull @Positive Integer prazoMeses,
		@NotNull SituacaoCredito situacao) {
}
