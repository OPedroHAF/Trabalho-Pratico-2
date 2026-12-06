package com.trabalho_pratico.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.trabalho_pratico.backend.dto.CriarContratoCreditoRequest;
import com.trabalho_pratico.backend.model.Agente;
import com.trabalho_pratico.backend.model.ContratoCredito;
import com.trabalho_pratico.backend.model.Endereco;
import com.trabalho_pratico.backend.model.PedidoAluguel;
import com.trabalho_pratico.backend.model.PerfilUsuario;
import com.trabalho_pratico.backend.model.SituacaoCredito;
import com.trabalho_pratico.backend.model.StatusPedido;
import com.trabalho_pratico.backend.model.TipoAgente;
import com.trabalho_pratico.backend.repository.AgenteRepository;
import com.trabalho_pratico.backend.repository.ContratoCreditoRepository;
import com.trabalho_pratico.backend.repository.PedidoAluguelRepository;
import com.trabalho_pratico.backend.security.UsuarioPrincipal;
import com.trabalho_pratico.backend.service.ContratoCreditoService;

class ContratoCreditoServiceTests {
	private final ContratoCreditoRepository contratoRepository = mock(ContratoCreditoRepository.class);
	private final PedidoAluguelRepository pedidoRepository = mock(PedidoAluguelRepository.class);
	private final AgenteRepository agenteRepository = mock(AgenteRepository.class);
	private final ContratoCreditoService service = new ContratoCreditoService(
			contratoRepository,
			pedidoRepository,
			agenteRepository);

	@Test
	void agenteEmpresaNaoPodeCriarContratoDeCredito() {
		when(agenteRepository.findById("agente-1")).thenReturn(Optional.of(new Agente(
				"agente-1",
				"Empresa",
				"12345678000199",
				endereco(),
				TipoAgente.EMPRESA)));

		ResponseStatusException erro = assertThrows(
				ResponseStatusException.class,
				() -> service.criar(
						new CriarContratoCreditoRequest(
								"pedido-1",
								java.math.BigDecimal.valueOf(10000),
								24),
						new UsuarioPrincipal("usuario-1", "agente@example.com", "hash", PerfilUsuario.AGENTE, "agente-1")));

		assertEquals(HttpStatus.FORBIDDEN, erro.getStatusCode());
		verify(pedidoRepository, never()).findById("pedido-1");
		verify(contratoRepository, never()).save(org.mockito.ArgumentMatchers.any());
	}

	@Test
	void bancoNaoPodeAssociarContratoAUmPedidoAindaNaoAprovado() {
		when(agenteRepository.findById("banco-1")).thenReturn(Optional.of(new Agente(
				"banco-1",
				"Banco",
				"12345678000199",
				endereco(),
				TipoAgente.BANCO)));
		when(pedidoRepository.findById("pedido-1")).thenReturn(Optional.of(new PedidoAluguel(
				"pedido-1",
				"cliente-1",
				"automovel-1",
				java.time.LocalDate.of(2027, 1, 1),
				java.time.LocalDate.of(2027, 1, 3),
				java.time.LocalDateTime.now(),
				StatusPedido.EM_ANALISE,
				null,
				null,
				null)));

		ResponseStatusException erro = assertThrows(
				ResponseStatusException.class,
				() -> service.criar(
						new CriarContratoCreditoRequest(
								"pedido-1",
								java.math.BigDecimal.valueOf(10000),
								24),
						new UsuarioPrincipal("usuario-1", "banco@example.com", "hash", PerfilUsuario.AGENTE, "banco-1")));

		assertEquals(HttpStatus.CONFLICT, erro.getStatusCode());
		verify(contratoRepository, never()).save(org.mockito.ArgumentMatchers.any());
	}

	@Test
	void pedidoNaoPodeReceberMaisDeUmContrato() {
		when(agenteRepository.findById("banco-1")).thenReturn(Optional.of(new Agente(
				"banco-1",
				"Banco",
				"12345678000199",
				endereco(),
				TipoAgente.BANCO)));
		when(pedidoRepository.findById("pedido-1")).thenReturn(Optional.of(new PedidoAluguel(
				"pedido-1",
				"cliente-1",
				"automovel-1",
				java.time.LocalDate.of(2027, 1, 1),
				java.time.LocalDate.of(2027, 1, 3),
				java.time.LocalDateTime.now(),
				StatusPedido.APROVADO,
				"agente-1",
				null,
				null)));
		when(contratoRepository.findByPedidoId("pedido-1")).thenReturn(Optional.of(new ContratoCredito(
				"contrato-existente",
				"pedido-1",
				"outro-banco",
				java.math.BigDecimal.valueOf(5000),
				12,
				SituacaoCredito.ATIVO)));

		ResponseStatusException erro = assertThrows(
				ResponseStatusException.class,
				() -> service.criar(
						new CriarContratoCreditoRequest(
								"pedido-1",
								java.math.BigDecimal.valueOf(10000),
								24),
						new UsuarioPrincipal("usuario-1", "banco@example.com", "hash", PerfilUsuario.AGENTE, "banco-1")));

		assertEquals(HttpStatus.CONFLICT, erro.getStatusCode());
		verify(contratoRepository, never()).save(org.mockito.ArgumentMatchers.any());
	}

	private Endereco endereco() {
		return new Endereco("Rua A", "1", "Centro", "Belo Horizonte", "MG", "30100000");
	}
}
