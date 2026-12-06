package com.trabalho_pratico.backend.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.trabalho_pratico.backend.model.Cliente;
import com.trabalho_pratico.backend.model.PerfilUsuario;
import com.trabalho_pratico.backend.repository.ClienteRepository;
import com.trabalho_pratico.backend.repository.AutomovelRepository;
import com.trabalho_pratico.backend.repository.PedidoAluguelRepository;
import com.trabalho_pratico.backend.repository.UsuarioRepository;
import com.trabalho_pratico.backend.security.UsuarioPrincipal;

@Service
public class ClienteService {
	private final ClienteRepository repository;
	private final UsuarioRepository usuarioRepository;
	private final AutomovelRepository automovelRepository;
	private final PedidoAluguelRepository pedidoRepository;

	public ClienteService(
			ClienteRepository repository,
			UsuarioRepository usuarioRepository,
			AutomovelRepository automovelRepository,
			PedidoAluguelRepository pedidoRepository) {
		this.repository = repository;
		this.usuarioRepository = usuarioRepository;
		this.automovelRepository = automovelRepository;
		this.pedidoRepository = pedidoRepository;
	}

	public List<Cliente> listar(UsuarioPrincipal usuario) {
		if (usuario.perfil() != PerfilUsuario.CLIENTE) {
			return repository.findAll();
		}
		if (usuario.perfilId() == null) {
			return List.of();
		}

		return repository.findById(usuario.perfilId())
				.map(List::of)
				.orElseGet(List::of);
	}

	public Cliente buscarPorId(String id, UsuarioPrincipal usuario) {
		Cliente cliente = repository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente não encontrado."));
		verificarAcesso(cliente, usuario);
		return cliente;
	}

	public Cliente criar(Cliente cliente, UsuarioPrincipal usuario) {
		verificarPerfilAgente(usuario);
		return repository.save(new Cliente(
				null,
				cliente.nome(),
				cliente.cpf(),
				cliente.rg(),
				cliente.profissao(),
				cliente.endereco(),
				cliente.rendimentos()));
	}

	public Cliente atualizar(String id, Cliente cliente, UsuarioPrincipal usuario) {
		buscarPorId(id, usuario);
		return repository.save(new Cliente(
				id,
				cliente.nome(),
				cliente.cpf(),
				cliente.rg(),
				cliente.profissao(),
				cliente.endereco(),
				cliente.rendimentos()));
	}

	@Transactional
	public void excluir(String id, UsuarioPrincipal usuario) {
		buscarPorId(id, usuario);
		if (pedidoRepository.existsByClienteId(id)
				|| automovelRepository.existsByProprietarioTipoAndProprietarioId(
						com.trabalho_pratico.backend.model.TipoProprietario.CLIENTE,
						id)) {
			throw new ResponseStatusException(
					HttpStatus.CONFLICT,
					"Não é possível excluir um cliente associado a pedidos ou automóveis.");
		}
		repository.deleteById(id);
		usuarioRepository.deleteByPerfilIdAndPerfil(id, PerfilUsuario.CLIENTE);
	}

	private void verificarAcesso(Cliente cliente, UsuarioPrincipal usuario) {
		if (usuario.perfil() == PerfilUsuario.CLIENTE && !cliente.id().equals(usuario.perfilId())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Você não pode acessar este cliente.");
		}
	}

	private void verificarPerfilAgente(UsuarioPrincipal usuario) {
		if (usuario.perfil() == PerfilUsuario.CLIENTE) {
			throw new ResponseStatusException(
					HttpStatus.FORBIDDEN,
					"Operação permitida apenas para agentes ou administradores.");
		}
	}
}
