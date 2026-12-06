package com.trabalho_pratico.backend;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.Validation;

import org.junit.jupiter.api.Test;

import com.trabalho_pratico.backend.model.Agente;
import com.trabalho_pratico.backend.model.Endereco;
import com.trabalho_pratico.backend.model.TipoAgente;

class AgenteValidationTests {
	@Test
	void exigeCnpjComQuatorzeNumerosEEstadoComSiglaValida() {
		try (var factory = Validation.buildDefaultValidatorFactory()) {
			var validator = factory.getValidator();

			assertTrue(validator.validate(agente("12345678000190", "SP")).isEmpty());
			assertFalse(validator.validate(agente("1234567800019", "SP")).isEmpty());
			assertFalse(validator.validate(agente("12345678000190", "São Paulo")).isEmpty());
		}
	}

	private Agente agente(String cnpj, String estado) {
		return new Agente(
				null,
				"Agente de teste",
				cnpj,
				new Endereco("Rua A", "1", "Centro", "São Paulo", estado, "01000000"),
				TipoAgente.EMPRESA);
	}
}
