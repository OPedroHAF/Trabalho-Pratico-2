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

import com.trabalho_pratico.backend.dto.AtualizarContratoCreditoRequest;
import com.trabalho_pratico.backend.dto.CriarContratoCreditoRequest;
import com.trabalho_pratico.backend.model.ContratoCredito;
import com.trabalho_pratico.backend.security.UsuarioPrincipal;
import com.trabalho_pratico.backend.service.ContratoCreditoService;

@RestController
@RequestMapping("/api/contratos-credito")
public class ContratoCreditoController {
	private final ContratoCreditoService service;

	public ContratoCreditoController(ContratoCreditoService service) {
		this.service = service;
	}

	@GetMapping
	public List<ContratoCredito> listar(@AuthenticationPrincipal UsuarioPrincipal usuario) {
		return service.listar(usuario);
	}

	@GetMapping("/{id}")
	public ContratoCredito buscarPorId(
			@PathVariable String id,
			@AuthenticationPrincipal UsuarioPrincipal usuario) {
		return service.buscarPorId(id, usuario);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ContratoCredito criar(
			@Valid @RequestBody CriarContratoCreditoRequest request,
			@AuthenticationPrincipal UsuarioPrincipal usuario) {
		return service.criar(request, usuario);
	}

	@PutMapping("/{id}")
	public ContratoCredito atualizar(
			@PathVariable String id,
			@Valid @RequestBody AtualizarContratoCreditoRequest request,
			@AuthenticationPrincipal UsuarioPrincipal usuario) {
		return service.atualizar(id, request, usuario);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void excluir(
			@PathVariable String id,
			@AuthenticationPrincipal UsuarioPrincipal usuario) {
		service.excluir(id, usuario);
	}
}
