package com.trabalho_pratico.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.trabalho_pratico.backend.model.Agente;

public record RegistroAgenteRequest(
		@NotBlank String chaveProvisionamento,
		@NotBlank @Email String email,
		@NotBlank @Size(min = 8) String senha,
		@NotNull @Valid Agente agente) {
}
