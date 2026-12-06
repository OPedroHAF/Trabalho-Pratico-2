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

import com.trabalho_pratico.backend.model.Cliente;
import com.trabalho_pratico.backend.model.PerfilUsuario;
import com.trabalho_pratico.backend.repository.ClienteRepository;
import com.trabalho_pratico.backend.repository.UsuarioRepository;
import com.trabalho_pratico.backend.security.UsuarioPrincipal;
import com.trabalho_pratico.backend.service.ClienteService;

class ClienteServiceSecurityTests {
	private final ClienteRepository clienteRepository = mock(ClienteRepository.class);
	private final UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
	private final ClienteService service = new ClienteService(clienteRepository, usuarioRepository);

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

	private Cliente cliente(String id) {
		return new Cliente(id, "Nome", "123", "456", "Profissão", null, java.util.List.of());
	}

	private UsuarioPrincipal usuarioCliente(String perfilId) {
		return new UsuarioPrincipal("usuario-id", "cliente@example.com", "hash", PerfilUsuario.CLIENTE, perfilId);
	}
}
