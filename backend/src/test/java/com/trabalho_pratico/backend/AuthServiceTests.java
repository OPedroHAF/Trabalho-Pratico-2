package com.trabalho_pratico.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.trabalho_pratico.backend.dto.RegistroAgenteRequest;
import com.trabalho_pratico.backend.dto.RegistroClienteRequest;
import com.trabalho_pratico.backend.model.Agente;
import com.trabalho_pratico.backend.model.Cliente;
import com.trabalho_pratico.backend.model.Endereco;
import com.trabalho_pratico.backend.model.PerfilUsuario;
import com.trabalho_pratico.backend.model.TipoAgente;
import com.trabalho_pratico.backend.model.Usuario;
import com.trabalho_pratico.backend.repository.AgenteRepository;
import com.trabalho_pratico.backend.repository.ClienteRepository;
import com.trabalho_pratico.backend.repository.UsuarioRepository;
import com.trabalho_pratico.backend.service.AuthService;

class AuthServiceTests {
	@Test
	void cadastroDeClienteArmazenaSenhaHashEPerfilCliente() {
		UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
		ClienteRepository clienteRepository = mock(ClienteRepository.class);
		AgenteRepository agenteRepository = mock(AgenteRepository.class);
		BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
		AuthService service = new AuthService(
				usuarioRepository,
				clienteRepository,
				agenteRepository,
				passwordEncoder,
				"chave-agente");
		Cliente clienteSalvo = new Cliente(
				"cliente-1",
				"Ana",
				"123",
				"456",
				"Professora",
				new Endereco("Rua A", "1", "Centro", "Cidade", "SP", "00000-000"),
				List.of());
		when(usuarioRepository.existsByEmail("ana@example.com")).thenReturn(false);
		when(clienteRepository.save(any(Cliente.class))).thenReturn(clienteSalvo);
		when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocacao -> {
			Usuario usuario = invocacao.getArgument(0);
			return new Usuario(
					"usuario-1",
					usuario.email(),
					usuario.senhaHash(),
					usuario.perfil(),
					usuario.perfilId());
		});

		var resposta = service.registrarCliente(new RegistroClienteRequest(
				" Ana@Example.com ",
				"senha-segura",
				clienteSalvo));

		assertEquals("ana@example.com", resposta.email());
		assertEquals(PerfilUsuario.CLIENTE, resposta.perfil());
		assertEquals("cliente-1", resposta.perfilId());
		ArgumentCaptor<Usuario> usuarioSalvo = ArgumentCaptor.forClass(Usuario.class);
		verify(usuarioRepository).save(usuarioSalvo.capture());
		assertTrue(passwordEncoder.matches("senha-segura", usuarioSalvo.getValue().senhaHash()));
	}

	@Test
	void cadastroDeAgenteExigeChaveDeProvisionamento() {
		UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
		ClienteRepository clienteRepository = mock(ClienteRepository.class);
		AgenteRepository agenteRepository = mock(AgenteRepository.class);
		AuthService service = new AuthService(
				usuarioRepository,
				clienteRepository,
				agenteRepository,
				new BCryptPasswordEncoder(),
				"chave-correta");
		Agente agente = new Agente(
				null,
				"Agente",
				"123",
				new Endereco("Rua A", "1", "Centro", "Cidade", "SP", "00000-000"),
				TipoAgente.EMPRESA);

		ResponseStatusException erro = assertThrows(
				ResponseStatusException.class,
				() -> service.registrarAgente(new RegistroAgenteRequest(
						"chave-errada",
						"agente@example.com",
						"senha-segura",
						agente)));

		assertEquals(HttpStatus.FORBIDDEN, erro.getStatusCode());
		verify(agenteRepository, never()).save(any(Agente.class));
		verify(usuarioRepository, never()).save(any(Usuario.class));
	}
}
