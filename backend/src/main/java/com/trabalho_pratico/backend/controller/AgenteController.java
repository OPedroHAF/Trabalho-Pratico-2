package com.trabalho_pratico.backend.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.trabalho_pratico.backend.dto.CriarAgenteRequest;
import com.trabalho_pratico.backend.model.Agente;
import com.trabalho_pratico.backend.security.UsuarioPrincipal;
import com.trabalho_pratico.backend.service.AgenteService;

@RestController
@RequestMapping("/api/agentes")
public class AgenteController {
	private final AgenteService service;

	public AgenteController(AgenteService service) {
		this.service = service;
	}

	@GetMapping
	public List<Agente> listar(@AuthenticationPrincipal UsuarioPrincipal usuario) {
		return service.listar(usuario);
	}

	@GetMapping("/{id}")
	public Agente buscarPorId(
			@PathVariable String id,
			@AuthenticationPrincipal UsuarioPrincipal usuario) {
		return service.buscarPorId(id, usuario);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Agente criar(
			@Valid @RequestBody CriarAgenteRequest request,
			@AuthenticationPrincipal UsuarioPrincipal usuario) {
		return service.criar(request, usuario);
	}

	@PutMapping("/{id}")
	public Agente atualizar(
			@PathVariable String id,
			@Valid @RequestBody Agente agente,
			@AuthenticationPrincipal UsuarioPrincipal usuario) {
		return service.atualizar(id, agente, usuario);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void excluir(
			@PathVariable String id,
			@AuthenticationPrincipal UsuarioPrincipal usuario) {
		service.excluir(id, usuario);
	}
}
