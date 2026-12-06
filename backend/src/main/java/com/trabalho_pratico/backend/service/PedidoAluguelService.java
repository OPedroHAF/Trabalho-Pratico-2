package com.trabalho_pratico.backend.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.trabalho_pratico.backend.dto.AvaliarPedidoRequest;
import com.trabalho_pratico.backend.dto.CriarPedidoRequest;
import com.trabalho_pratico.backend.model.AvaliacaoFinanceira;
import com.trabalho_pratico.backend.model.PerfilUsuario;
import com.trabalho_pratico.backend.model.PedidoAluguel;
import com.trabalho_pratico.backend.model.StatusPedido;
import com.trabalho_pratico.backend.repository.AgenteRepository;
import com.trabalho_pratico.backend.repository.AutomovelRepository;
import com.trabalho_pratico.backend.repository.ClienteRepository;
import com.trabalho_pratico.backend.repository.PedidoAluguelRepository;
import com.trabalho_pratico.backend.security.UsuarioPrincipal;

@Service
public class PedidoAluguelService {
	private static final List<StatusPedido> STATUS_RESERVANDO_AUTOMOVEL = List.of(
			StatusPedido.EM_ANALISE,
			StatusPedido.APROVADO,
			StatusPedido.CONTRATO_EM_EXECUCAO);

	private final PedidoAluguelRepository pedidoRepository;
	private final ClienteRepository clienteRepository;
	private final AutomovelRepository automovelRepository;
	private final AgenteRepository agenteRepository;

	public PedidoAluguelService(
			PedidoAluguelRepository pedidoRepository,
			ClienteRepository clienteRepository,
			AutomovelRepository automovelRepository,
			AgenteRepository agenteRepository) {
		this.pedidoRepository = pedidoRepository;
		this.clienteRepository = clienteRepository;
		this.automovelRepository = automovelRepository;
		this.agenteRepository = agenteRepository;
	}

	public List<PedidoAluguel> listar(UsuarioPrincipal usuario) {
		if (usuario.perfil() == PerfilUsuario.CLIENTE) {
			return pedidoRepository.findByClienteIdOrderByDataCriacaoDesc(usuario.perfilId());
		}
		return pedidoRepository.findAll();
	}

	public List<PedidoAluguel> listarPendentes(UsuarioPrincipal usuario) {
		verificarAgente(usuario);
		return pedidoRepository.findByStatusOrderByDataCriacaoAsc(StatusPedido.EM_ANALISE);
	}

	public PedidoAluguel buscarPorId(String id, UsuarioPrincipal usuario) {
		PedidoAluguel pedido = pedidoRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido não encontrado."));
		verificarAcesso(pedido, usuario);
		return pedido;
	}

	public PedidoAluguel criar(CriarPedidoRequest request, UsuarioPrincipal usuario) {
		verificarCliente(usuario);
		if (!clienteRepository.existsById(usuario.perfilId())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "O cadastro de cliente não foi encontrado.");
		}
		verificarPeriodo(request.dataInicio(), request.dataFim());
		verificarDisponibilidade(request.automovelId(), request.dataInicio(), request.dataFim(), null);
		if (!automovelRepository.existsById(request.automovelId())) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Automóvel não encontrado.");
		}
		return pedidoRepository.save(new PedidoAluguel(
				null,
				usuario.perfilId(),
				request.automovelId(),
				request.dataInicio(),
				request.dataFim(),
				LocalDateTime.now(),
				StatusPedido.EM_ANALISE,
				null,
				null,
				null));
	}

	public PedidoAluguel atualizar(String id, CriarPedidoRequest request, UsuarioPrincipal usuario) {
		PedidoAluguel atual = buscarPorId(id, usuario);
		verificarCliente(usuario);
		verificarEdicaoPermitida(atual);
		verificarPeriodo(request.dataInicio(), request.dataFim());
		if (!automovelRepository.existsById(request.automovelId())) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Automóvel não encontrado.");
		}
		verificarDisponibilidade(request.automovelId(), request.dataInicio(), request.dataFim(), id);
		return pedidoRepository.save(new PedidoAluguel(
				atual.id(),
				atual.clienteId(),
				request.automovelId(),
				request.dataInicio(),
				request.dataFim(),
				atual.dataCriacao(),
				atual.status(),
				atual.agenteResponsavelId(),
				atual.avaliacao(),
				atual.contratoCreditoId()));
	}

	public PedidoAluguel cancelar(String id, UsuarioPrincipal usuario) {
		PedidoAluguel atual = buscarPorId(id, usuario);
		verificarCliente(usuario);
		if (atual.status() != StatusPedido.EM_ANALISE && atual.status() != StatusPedido.APROVADO) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Este pedido não pode mais ser cancelado.");
		}
		return salvarComStatus(atual, StatusPedido.CANCELADO, atual.agenteResponsavelId(), atual.avaliacao());
	}

	public PedidoAluguel avaliar(String id, AvaliarPedidoRequest request, UsuarioPrincipal usuario) {
		verificarAgente(usuario);
		if (!agenteRepository.existsById(usuario.perfilId())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "O cadastro de agente não foi encontrado.");
		}
		PedidoAluguel atual = pedidoRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido não encontrado."));
		if (atual.status() != StatusPedido.EM_ANALISE) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Somente pedidos em análise podem ser avaliados.");
		}
		AvaliacaoFinanceira avaliacao = new AvaliacaoFinanceira(
				usuario.perfilId(),
				LocalDateTime.now(),
				request.parecer(),
				request.justificativa().trim());
		StatusPedido status = request.parecer() == com.trabalho_pratico.backend.model.ParecerFinanceiro.APROVADO
				? StatusPedido.APROVADO
				: StatusPedido.REPROVADO;
		return salvarComStatus(atual, status, usuario.perfilId(), avaliacao);
	}

	private PedidoAluguel salvarComStatus(
			PedidoAluguel pedido,
			StatusPedido status,
			String agenteResponsavelId,
			AvaliacaoFinanceira avaliacao) {
		return pedidoRepository.save(new PedidoAluguel(
				pedido.id(),
				pedido.clienteId(),
				pedido.automovelId(),
				pedido.dataInicio(),
				pedido.dataFim(),
				pedido.dataCriacao(),
				status,
				agenteResponsavelId,
				avaliacao,
				pedido.contratoCreditoId()));
	}

	private void verificarPeriodo(java.time.LocalDate inicio, java.time.LocalDate fim) {
		if (!fim.isAfter(inicio)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A data final deve ser posterior à data inicial.");
		}
	}

	private void verificarDisponibilidade(
			String automovelId,
			java.time.LocalDate inicio,
			java.time.LocalDate fim,
			String pedidoIgnoradoId) {
		boolean conflita = pedidoRepository.findByAutomovelIdAndStatusIn(automovelId, STATUS_RESERVANDO_AUTOMOVEL)
				.stream()
				.anyMatch(pedido -> !pedido.id().equals(pedidoIgnoradoId)
						&& !inicio.isAfter(pedido.dataFim())
						&& !fim.isBefore(pedido.dataInicio()));
		if (conflita) {
			throw new ResponseStatusException(
					HttpStatus.CONFLICT,
					"O automóvel já possui um pedido ativo nesse período.");
		}
	}

	private void verificarEdicaoPermitida(PedidoAluguel pedido) {
		if (pedido.status() != StatusPedido.EM_ANALISE) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Somente pedidos em análise podem ser editados.");
		}
	}

	private void verificarAcesso(PedidoAluguel pedido, UsuarioPrincipal usuario) {
		if (usuario.perfil() == PerfilUsuario.CLIENTE && !pedido.clienteId().equals(usuario.perfilId())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Você não pode acessar este pedido.");
		}
	}

	private void verificarCliente(UsuarioPrincipal usuario) {
		if (usuario.perfil() != PerfilUsuario.CLIENTE || usuario.perfilId() == null) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Operação permitida apenas a clientes.");
		}
	}

	private void verificarAgente(UsuarioPrincipal usuario) {
		if (usuario.perfil() != PerfilUsuario.AGENTE || usuario.perfilId() == null) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Operação permitida apenas a agentes.");
		}
	}
}
