package com.trabalho_pratico.backend.config;

import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.trabalho_pratico.backend.model.PerfilUsuario;
import com.trabalho_pratico.backend.model.Usuario;
import com.trabalho_pratico.backend.repository.UsuarioRepository;

@Component
public class AdminAccountInitializer implements ApplicationRunner {
	private final UsuarioRepository usuarioRepository;
	private final PasswordEncoder passwordEncoder;
	private final String email;
	private final String senha;

	public AdminAccountInitializer(
			UsuarioRepository usuarioRepository,
			PasswordEncoder passwordEncoder,
			@Value("${app.admin.email:}") String email,
			@Value("${app.admin.password:}") String senha) {
		this.usuarioRepository = usuarioRepository;
		this.passwordEncoder = passwordEncoder;
		this.email = email;
		this.senha = senha;
	}

	@Override
	public void run(ApplicationArguments args) {
		if (email.isBlank() && senha.isBlank()) {
			return;
		}
		if (email.isBlank() || senha.isBlank()) {
			throw new IllegalStateException("Configure ADMIN_EMAIL e ADMIN_PASSWORD juntos.");
		}
		if (senha.length() < 12) {
			throw new IllegalStateException("ADMIN_PASSWORD deve ter pelo menos 12 caracteres.");
		}

		String emailNormalizado = email.trim().toLowerCase(Locale.ROOT);
		var contaExistente = usuarioRepository.findByEmail(emailNormalizado);
		if (contaExistente.isPresent()) {
			if (contaExistente.get().perfil() != PerfilUsuario.ADMIN) {
				throw new IllegalStateException(
						"ADMIN_EMAIL já está associado a uma conta que não é administradora.");
			}
			return;
		}

		usuarioRepository.save(new Usuario(
				null,
				emailNormalizado,
				passwordEncoder.encode(senha),
				PerfilUsuario.ADMIN,
				null));
	}
}
