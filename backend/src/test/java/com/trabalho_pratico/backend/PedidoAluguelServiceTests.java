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

import com.trabalho_pratico.backend.dto.AvaliarPedidoRequest;
import com.trabalho_pratico.backend.dto.CriarPedidoRequest;
import com.trabalho_pratico.backend.model.ParecerFinanceiro;
import com.trabalho_pratico.backend.model.PerfilUsuario;
import com.trabalho_pratico.backend.model.PedidoAluguel;
import com.trabalho_pratico.backend.model.StatusPedido;
import com.trabalho_pratico.backend.repository.AgenteRepository;
import com.trabalho_pratico.backend.repository.AutomovelRepository;
import com.trabalho_pratico.backend.repository.ClienteRepository;
import com.trabalho_pratico.backend.repository.PedidoAluguelRepository;
import com.trabalho_pratico.backend.security.UsuarioPrincipal;
import com.trabalho_pratico.backend.service.PedidoAluguelService;

class PedidoAluguelServiceTests {
	private final PedidoAluguelRepository pedidoRepository = mock(PedidoAluguelRepository.class);
	private final ClienteRepository clienteRepository = mock(ClienteRepository.class);
	private final AutomovelRepository automovelRepository = mock(AutomovelRepository.class);
	private final AgenteRepository agenteRepository = mock(AgenteRepository.class);
	private final PedidoAluguelService service = new PedidoAluguelService(
			pedidoRepository,
			clienteRepository,
			automovelRepository,
			agenteRepository);

	@Test
	void clienteNaoPodeConsultarPedidoDeOutroCliente() {
		when(pedidoRepository.findById("pedido-1")).thenReturn(Optional.of(pedido("cliente-1", StatusPedido.EM_ANALISE)));

		ResponseStatusException erro = assertThrows(
				ResponseStatusException.class,
				() -> service.buscarPorId("pedido-1", usuario(PerfilUsuario.CLIENTE, "cliente-2")));

		assertEquals(HttpStatus.FORBIDDEN, erro.getStatusCode());
	}

	@Test
	void pedidoCanceladoNaoPodeReceberAvaliacao() {
		when(agenteRepository.existsById("agente-1")).thenReturn(true);
		when(pedidoRepository.findById("pedido-1")).thenReturn(Optional.of(pedido("cliente-1", StatusPedido.CANCELADO)));

		ResponseStatusException erro = assertThrows(
				ResponseStatusException.class,
				() -> service.avaliar(
						"pedido-1",
						new AvaliarPedidoRequest(ParecerFinanceiro.APROVADO, "Análise concluída."),
						usuario(PerfilUsuario.AGENTE, "agente-1")));

		assertEquals(HttpStatus.CONFLICT, erro.getStatusCode());
		verify(pedidoRepository, never()).save(org.mockito.ArgumentMatchers.any(PedidoAluguel.class));
	}

	@Test
	void administradorNaoPodeRealizarAvaliacaoFinanceira() {
		ResponseStatusException erro = assertThrows(
				ResponseStatusException.class,
				() -> service.avaliar(
						"pedido-1",
						new AvaliarPedidoRequest(ParecerFinanceiro.APROVADO, "Análise concluída."),
						usuario(PerfilUsuario.ADMIN, null)));

		assertEquals(HttpStatus.FORBIDDEN, erro.getStatusCode());
		verify(agenteRepository, never()).existsById("agente-1");
	}

	@Test
	void pedidoSobrepostoParaMesmoAutomovelEhRecusado() {
		when(clienteRepository.existsById("cliente-1")).thenReturn(true);
		when(pedidoRepository.findByAutomovelIdAndStatusIn(
				org.mockito.ArgumentMatchers.eq("automovel-1"),
				org.mockito.ArgumentMatchers.anyList()))
				.thenReturn(java.util.List.of(new PedidoAluguel(
						"existente",
						"outro-cliente",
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
						new CriarPedidoRequest(
								"automovel-1",
								java.time.LocalDate.of(2027, 1, 3),
								java.time.LocalDate.of(2027, 1, 5)),
						usuario(PerfilUsuario.CLIENTE, "cliente-1")));

		assertEquals(HttpStatus.CONFLICT, erro.getStatusCode());
		verify(pedidoRepository, never()).save(org.mockito.ArgumentMatchers.any(PedidoAluguel.class));
	}

	private PedidoAluguel pedido(String clienteId, StatusPedido status) {
		return new PedidoAluguel(
				"pedido-1",
				clienteId,
				"automovel-1",
				java.time.LocalDate.of(2027, 1, 1),
				java.time.LocalDate.of(2027, 1, 3),
				java.time.LocalDateTime.now(),
				status,
				null,
				null,
				null);
	}

	private UsuarioPrincipal usuario(PerfilUsuario perfil, String perfilId) {
		return new UsuarioPrincipal("usuario-1", "teste@example.com", "hash", perfil, perfilId);
	}
}
