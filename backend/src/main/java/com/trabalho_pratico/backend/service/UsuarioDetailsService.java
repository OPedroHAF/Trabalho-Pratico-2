package com.trabalho_pratico.backend.service;

import java.util.Locale;

import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.trabalho_pratico.backend.model.Usuario;
import com.trabalho_pratico.backend.repository.UsuarioRepository;
import com.trabalho_pratico.backend.security.UsuarioPrincipal;

@Service
public class UsuarioDetailsService implements UserDetailsService {
	private final UsuarioRepository repository;

	public UsuarioDetailsService(UsuarioRepository repository) {
		this.repository = repository;
	}

	@Override
	public UsuarioPrincipal loadUserByUsername(String email) throws UsernameNotFoundException {
		Usuario usuario = repository.findByEmail(email.toLowerCase(Locale.ROOT))
				.orElseThrow(() -> new UsernameNotFoundException("Conta não encontrada."));

		return new UsuarioPrincipal(
				usuario.id(),
				usuario.email(),
				usuario.senhaHash(),
				usuario.perfil(),
				usuario.perfilId());
	}
}
