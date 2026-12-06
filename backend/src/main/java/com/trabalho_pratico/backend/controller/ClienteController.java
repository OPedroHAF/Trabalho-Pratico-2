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

import com.trabalho_pratico.backend.model.Cliente;
import com.trabalho_pratico.backend.security.UsuarioPrincipal;
import com.trabalho_pratico.backend.service.ClienteService;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {
	private final ClienteService service;

	public ClienteController(ClienteService service) {
		this.service = service;
	}

	@GetMapping
	public List<Cliente> listar(@AuthenticationPrincipal UsuarioPrincipal usuario) {
		return service.listar(usuario);
	}

	@GetMapping("/{id}")
	public Cliente buscarPorId(
			@PathVariable String id,
			@AuthenticationPrincipal UsuarioPrincipal usuario) {
		return service.buscarPorId(id, usuario);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Cliente criar(
			@Valid @RequestBody Cliente cliente,
			@AuthenticationPrincipal UsuarioPrincipal usuario) {
		return service.criar(cliente, usuario);
	}

	@PutMapping("/{id}")
	public Cliente atualizar(
			@PathVariable String id,
			@Valid @RequestBody Cliente cliente,
			@AuthenticationPrincipal UsuarioPrincipal usuario) {
		return service.atualizar(id, cliente, usuario);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void excluir(
			@PathVariable String id,
			@AuthenticationPrincipal UsuarioPrincipal usuario) {
		service.excluir(id, usuario);
	}
}
