package com.trabalho_pratico.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.trabalho_pratico.backend.model.Cliente;

public record RegistroClienteRequest(
		@NotBlank @Email String email,
		@NotBlank @Size(min = 8) String senha,
		@NotNull @Valid Cliente cliente) {
}
