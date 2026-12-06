package com.trabalho_pratico.backend;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.Validation;

import org.junit.jupiter.api.Test;

import com.trabalho_pratico.backend.model.Cliente;
import com.trabalho_pratico.backend.model.Endereco;
import com.trabalho_pratico.backend.model.Rendimento;

class ClienteValidationTests {
	@Test
	void aceitaNoMaximoTresRendimentos() {
		try (var factory = Validation.buildDefaultValidatorFactory()) {
			var validator = factory.getValidator();

			assertTrue(validator.validate(clienteComRendimentos(3)).isEmpty());
			assertFalse(validator.validate(clienteComRendimentos(4)).isEmpty());
		}
	}

	@Test
	void aceitaRgAusenteMasExigeCpfComOnzeNumeros() {
		try (var factory = Validation.buildDefaultValidatorFactory()) {
			var validator = factory.getValidator();

			assertTrue(validator.validate(cliente("12345678900", null, 0)).isEmpty());
			assertFalse(validator.validate(cliente("1234567890", null, 0)).isEmpty());
		}
	}

	private Cliente clienteComRendimentos(int quantidade) {
		return cliente("12345678900", "1234567", quantidade);
	}

	private Cliente cliente(String cpf, String rg, int quantidade) {
		var rendimentos = java.util.stream.IntStream.range(0, quantidade)
				.mapToObj(indice -> new Rendimento("Empresa " + indice, BigDecimal.valueOf(1000)))
				.toList();

		return new Cliente(
				null,
				"Cliente de teste",
				cpf,
				rg,
				"Profissão",
				new Endereco("Rua A", "1", "Centro", "Cidade", "SP", "00000-000"),
				List.copyOf(rendimentos));
	}
}
