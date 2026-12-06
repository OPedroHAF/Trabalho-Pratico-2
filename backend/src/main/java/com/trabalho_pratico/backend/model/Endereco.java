package com.trabalho_pratico.backend.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record Endereco(
		@NotBlank String rua,
		@NotBlank String numero,
		@NotBlank String bairro,
		@NotBlank String cidade,
		@NotBlank @Pattern(regexp = "[A-Z]{2}") String estado,
		@NotBlank String cep) {
}
