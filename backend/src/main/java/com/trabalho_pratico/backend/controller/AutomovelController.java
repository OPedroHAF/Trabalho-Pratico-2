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

import com.trabalho_pratico.backend.model.Automovel;
import com.trabalho_pratico.backend.security.UsuarioPrincipal;
import com.trabalho_pratico.backend.service.AutomovelService;

@RestController
@RequestMapping("/api/automoveis")
public class AutomovelController {
	private final AutomovelService service;

	public AutomovelController(AutomovelService service) {
		this.service = service;
	}

	@GetMapping
	public List<Automovel> listar() {
		return service.listar();
	}

	@GetMapping("/{id}")
	public Automovel buscarPorId(@PathVariable String id) {
		return service.buscarPorId(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Automovel criar(
			@Valid @RequestBody Automovel automovel,
			@AuthenticationPrincipal UsuarioPrincipal usuario) {
		return service.criar(automovel, usuario);
	}

	@PutMapping("/{id}")
	public Automovel atualizar(
			@PathVariable String id,
			@Valid @RequestBody Automovel automovel,
			@AuthenticationPrincipal UsuarioPrincipal usuario) {
		return service.atualizar(id, automovel, usuario);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void excluir(
			@PathVariable String id,
			@AuthenticationPrincipal UsuarioPrincipal usuario) {
		service.excluir(id, usuario);
	}
}
