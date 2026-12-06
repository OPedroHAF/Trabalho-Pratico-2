package com.trabalho_pratico.backend.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "automoveis")
public record Automovel(
		@Id String id,
		@NotBlank String marca,
		@NotBlank String modelo,
		@Min(1886) @Max(2100) int ano,
		@NotBlank @Pattern(regexp = "(?i)[A-Z]{3}[0-9][A-Z0-9][0-9]{2}") String placa,
		@NotBlank String identificador,
		@NotNull TipoProprietario proprietarioTipo,
		@NotBlank String proprietarioId) {
}
