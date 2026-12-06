package com.trabalho_pratico.backend.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "agentes")
public record Agente(
		@Id String id,
		@NotBlank String nome,
		@NotBlank @Pattern(regexp = "\\d{14}") String cnpj,
		@NotNull @Valid Endereco endereco,
		@NotNull TipoAgente tipo) {
}
