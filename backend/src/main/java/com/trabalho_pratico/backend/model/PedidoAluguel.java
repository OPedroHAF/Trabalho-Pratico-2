package com.trabalho_pratico.backend.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "pedidos_aluguel")
public record PedidoAluguel(
		@Id String id,
		@NotBlank String clienteId,
		@NotBlank String automovelId,
		@NotNull LocalDate dataInicio,
		@NotNull LocalDate dataFim,
		@NotNull LocalDateTime dataCriacao,
		@NotNull StatusPedido status,
		String agenteResponsavelId,
		@Valid AvaliacaoFinanceira avaliacao,
		String contratoCreditoId) {
}
