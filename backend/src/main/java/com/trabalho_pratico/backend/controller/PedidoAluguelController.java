package com.trabalho_pratico.backend.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.trabalho_pratico.backend.dto.AvaliarPedidoRequest;
import com.trabalho_pratico.backend.dto.CriarPedidoRequest;
import com.trabalho_pratico.backend.model.PedidoAluguel;
import com.trabalho_pratico.backend.security.UsuarioPrincipal;
import com.trabalho_pratico.backend.service.PedidoAluguelService;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoAluguelController {
	private final PedidoAluguelService service;

	public PedidoAluguelController(PedidoAluguelService service) {
		this.service = service;
	}

	@GetMapping
	public List<PedidoAluguel> listar(@AuthenticationPrincipal UsuarioPrincipal usuario) {
		return service.listar(usuario);
	}

	@GetMapping("/pendentes")
	public List<PedidoAluguel> listarPendentes(@AuthenticationPrincipal UsuarioPrincipal usuario) {
		return service.listarPendentes(usuario);
	}

	@GetMapping("/{id}")
	public PedidoAluguel buscarPorId(
			@PathVariable String id,
			@AuthenticationPrincipal UsuarioPrincipal usuario) {
		return service.buscarPorId(id, usuario);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public PedidoAluguel criar(
			@Valid @RequestBody CriarPedidoRequest request,
			@AuthenticationPrincipal UsuarioPrincipal usuario) {
		return service.criar(request, usuario);
	}

	@PutMapping("/{id}")
	public PedidoAluguel atualizar(
			@PathVariable String id,
			@Valid @RequestBody CriarPedidoRequest request,
			@AuthenticationPrincipal UsuarioPrincipal usuario) {
		return service.atualizar(id, request, usuario);
	}

	@PostMapping("/{id}/cancelar")
	public PedidoAluguel cancelar(
			@PathVariable String id,
			@AuthenticationPrincipal UsuarioPrincipal usuario) {
		return service.cancelar(id, usuario);
	}

	@PostMapping("/{id}/avaliacao")
	public PedidoAluguel avaliar(
			@PathVariable String id,
			@Valid @RequestBody AvaliarPedidoRequest request,
			@AuthenticationPrincipal UsuarioPrincipal usuario) {
		return service.avaliar(id, request, usuario);
	}
}
