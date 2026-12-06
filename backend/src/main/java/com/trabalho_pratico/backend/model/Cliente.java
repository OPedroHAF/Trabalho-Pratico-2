package com.trabalho_pratico.backend.model;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "clientes")
public record Cliente(
		@Id String id,
		@NotBlank String nome,
		@NotBlank @Pattern(regexp = "\\d{11}") String cpf,
		@Size(max = 20) String rg,
		@NotBlank String profissao,
		@NotNull @Valid Endereco endereco,
		@NotNull @Size(max = 3) List<@NotNull @Valid Rendimento> rendimentos) {
}
