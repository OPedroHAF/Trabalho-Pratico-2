package com.trabalho_pratico.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.trabalho_pratico.backend.config.AdminAccountInitializer;
import com.trabalho_pratico.backend.model.PerfilUsuario;
import com.trabalho_pratico.backend.model.Usuario;
import com.trabalho_pratico.backend.repository.UsuarioRepository;

class AdminAccountInitializerTests {
	@Test
	void criaContaAdministradoraComSenhaArmazenadaComoHash() {
		UsuarioRepository repository = mock(UsuarioRepository.class);
		BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
		AdminAccountInitializer initializer = new AdminAccountInitializer(
				repository,
				passwordEncoder,
				" Admin@Example.com ",
				"senha-administrativa-segura");
		when(repository.findByEmail("admin@example.com")).thenReturn(Optional.empty());

		initializer.run(new DefaultApplicationArguments(new String[0]));

		var captor = org.mockito.ArgumentCaptor.forClass(Usuario.class);
		verify(repository).save(captor.capture());
		Usuario saved = captor.getValue();
		assertEquals("admin@example.com", saved.email());
		assertEquals(PerfilUsuario.ADMIN, saved.perfil());
		assertEquals(null, saved.perfilId());
		assertTrue(passwordEncoder.matches("senha-administrativa-segura", saved.senhaHash()));
		assertFalse(saved.senhaHash().equals("senha-administrativa-segura"));
	}

	@Test
	void naoCriaContaQuandoAsCredenciaisNaoEstaoConfiguradas() {
		UsuarioRepository repository = mock(UsuarioRepository.class);
		AdminAccountInitializer initializer = new AdminAccountInitializer(
				repository,
				new BCryptPasswordEncoder(),
				"",
				"");

		initializer.run(new DefaultApplicationArguments(new String[0]));

		verify(repository, never()).save(any(Usuario.class));
	}

	@Test
	void exigeAsDuasConfiguracoesERecusaEmailDeOutraConta() {
		UsuarioRepository repository = mock(UsuarioRepository.class);
		BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

		AdminAccountInitializer incomplete = new AdminAccountInitializer(
				repository,
				passwordEncoder,
				"admin@example.com",
				"");
		assertThrows(
				IllegalStateException.class,
				() -> incomplete.run(new DefaultApplicationArguments(new String[0])));

		AdminAccountInitializer colliding = new AdminAccountInitializer(
				repository,
				passwordEncoder,
				"client@example.com",
				"senha-administrativa-segura");
		when(repository.findByEmail("client@example.com")).thenReturn(Optional.of(
				new Usuario("user-id", "client@example.com", "hash", PerfilUsuario.CLIENTE, "client-id")));
		assertThrows(
				IllegalStateException.class,
				() -> colliding.run(new DefaultApplicationArguments(new String[0])));
		verify(repository, never()).save(any(Usuario.class));
	}
}
