package com.trabalho_pratico.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.trabalho_pratico.backend.model.Cliente;
import com.trabalho_pratico.backend.model.PerfilUsuario;
import com.trabalho_pratico.backend.repository.ClienteRepository;
import com.trabalho_pratico.backend.repository.AutomovelRepository;
import com.trabalho_pratico.backend.repository.PedidoAluguelRepository;
import com.trabalho_pratico.backend.repository.UsuarioRepository;
import com.trabalho_pratico.backend.security.UsuarioPrincipal;
import com.trabalho_pratico.backend.service.ClienteService;

class ClienteServiceSecurityTests {
	private final ClienteRepository clienteRepository = mock(ClienteRepository.class);
	private final UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
	private final AutomovelRepository automovelRepository = mock(AutomovelRepository.class);
	private final PedidoAluguelRepository pedidoRepository = mock(PedidoAluguelRepository.class);
	private final ClienteService service = new ClienteService(
			clienteRepository,
			usuarioRepository,
			automovelRepository,
			pedidoRepository);

	@Test
	void clienteNaoPodeConsultarPerfilDeOutroCliente() {
		Cliente cliente = cliente("outro-cliente");
		UsuarioPrincipal usuario = usuarioCliente("meu-cliente");
		when(clienteRepository.findById("outro-cliente")).thenReturn(Optional.of(cliente));

		ResponseStatusException erro = assertThrows(
				ResponseStatusException.class,
				() -> service.buscarPorId("outro-cliente", usuario));

		assertEquals(HttpStatus.FORBIDDEN, erro.getStatusCode());
	}

	@Test
	void clienteNaoPodeCriarPerfilAdicional() {
		ResponseStatusException erro = assertThrows(
				ResponseStatusException.class,
				() -> service.criar(cliente(null), usuarioCliente("meu-cliente")));

		assertEquals(HttpStatus.FORBIDDEN, erro.getStatusCode());
		verify(clienteRepository, never()).save(cliente(null));
	}

	@Test
	void administradorPodeConsultarEAdministrarClientes() {
		UsuarioPrincipal administrador = new UsuarioPrincipal(
				"admin-id",
				"admin@example.com",
				"hash",
				PerfilUsuario.ADMIN,
				null);
		Cliente cliente = cliente("cliente-1");
		when(clienteRepository.findAll()).thenReturn(java.util.List.of(cliente));
		when(clienteRepository.save(any(Cliente.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

		assertEquals(java.util.List.of(cliente), service.listar(administrador));
		Cliente criado = service.criar(cliente(null), administrador);
		assertNull(criado.id());
		assertEquals(cliente.nome(), criado.nome());
		verify(clienteRepository).save(any(Cliente.class));
	}

	@Test
	void clienteComPedidosNaoPodeSerExcluido() {
		when(clienteRepository.findById("cliente-1")).thenReturn(Optional.of(cliente("cliente-1")));
		when(pedidoRepository.existsByClienteId("cliente-1")).thenReturn(true);
		UsuarioPrincipal administrador = new UsuarioPrincipal(
				"admin-id",
				"admin@example.com",
				"hash",
				PerfilUsuario.ADMIN,
				null);

		ResponseStatusException erro = assertThrows(
				ResponseStatusException.class,
				() -> service.excluir("cliente-1", administrador));

		assertEquals(HttpStatus.CONFLICT, erro.getStatusCode());
		verify(clienteRepository, never()).deleteById("cliente-1");
	}

	private Cliente cliente(String id) {
		return new Cliente(id, "Nome", "123", "456", "Profissão", null, java.util.List.of());
	}

	private UsuarioPrincipal usuarioCliente(String perfilId) {
		return new UsuarioPrincipal("usuario-id", "cliente@example.com", "hash", PerfilUsuario.CLIENTE, perfilId);
	}
}
