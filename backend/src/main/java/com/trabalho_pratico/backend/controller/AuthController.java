package com.trabalho_pratico.backend.controller;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.trabalho_pratico.backend.dto.RegistroAgenteRequest;
import com.trabalho_pratico.backend.dto.RegistroClienteRequest;
import com.trabalho_pratico.backend.dto.UsuarioResponse;
import com.trabalho_pratico.backend.security.UsuarioPrincipal;
import com.trabalho_pratico.backend.service.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	private final AuthService service;

	public AuthController(AuthService service) {
		this.service = service;
	}

	@GetMapping("/csrf")
	public CsrfToken csrfToken(CsrfToken csrfToken) {
		return csrfToken;
	}

	@GetMapping("/me")
	public UsuarioResponse usuarioAtual(@AuthenticationPrincipal UsuarioPrincipal usuario) {
		return new UsuarioResponse(usuario.id(), usuario.email(), usuario.perfil(), usuario.perfilId());
	}

	@PostMapping("/clientes")
	@ResponseStatus(HttpStatus.CREATED)
	public UsuarioResponse registrarCliente(@Valid @RequestBody RegistroClienteRequest request) {
		return service.registrarCliente(request);
	}

	@PostMapping("/agentes")
	@ResponseStatus(HttpStatus.CREATED)
	public UsuarioResponse registrarAgente(@Valid @RequestBody RegistroAgenteRequest request) {
		return service.registrarAgente(request);
	}
}
