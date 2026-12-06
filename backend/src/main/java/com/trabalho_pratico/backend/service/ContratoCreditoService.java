package com.trabalho_pratico.backend.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.trabalho_pratico.backend.dto.AtualizarContratoCreditoRequest;
import com.trabalho_pratico.backend.dto.CriarContratoCreditoRequest;
import com.trabalho_pratico.backend.model.Agente;
import com.trabalho_pratico.backend.model.ContratoCredito;
import com.trabalho_pratico.backend.model.PerfilUsuario;
import com.trabalho_pratico.backend.model.PedidoAluguel;
import com.trabalho_pratico.backend.model.SituacaoCredito;
import com.trabalho_pratico.backend.model.StatusPedido;
import com.trabalho_pratico.backend.model.TipoAgente;
import com.trabalho_pratico.backend.repository.AgenteRepository;
import com.trabalho_pratico.backend.repository.ContratoCreditoRepository;
import com.trabalho_pratico.backend.repository.PedidoAluguelRepository;
import com.trabalho_pratico.backend.security.UsuarioPrincipal;

@Service
public class ContratoCreditoService {
	private final ContratoCreditoRepository contratoRepository;
	private final PedidoAluguelRepository pedidoRepository;
	private final AgenteRepository agenteRepository;

	public ContratoCreditoService(
			ContratoCreditoRepository contratoRepository,
			PedidoAluguelRepository pedidoRepository,
			AgenteRepository agenteRepository) {
		this.contratoRepository = contratoRepository;
		this.pedidoRepository = pedidoRepository;
		this.agenteRepository = agenteRepository;
	}

	public List<ContratoCredito> listar(UsuarioPrincipal usuario) {
		if (usuario.perfil() == PerfilUsuario.ADMIN) {
			return contratoRepository.findAll();
		}
		if (usuario.perfil() == PerfilUsuario.AGENTE && agenteBanco(usuario.perfilId())) {
			return contratoRepository.findByAgenteBancoId(usuario.perfilId());
		}
		if (usuario.perfil() == PerfilUsuario.CLIENTE) {
			return pedidoRepository.findByClienteIdOrderByDataCriacaoDesc(usuario.perfilId()).stream()
					.map(PedidoAluguel::contratoCreditoId)
					.filter(java.util.Objects::nonNull)
					.map(contratoRepository::findById)
					.flatMap(java.util.Optional::stream)
					.toList();
		}
		throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Você não pode consultar contratos de crédito.");
	}

	public ContratoCredito buscarPorId(String id, UsuarioPrincipal usuario) {
		ContratoCredito contrato = contratoRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contrato não encontrado."));
		verificarAcesso(contrato, usuario);
		return contrato;
	}

	@Transactional
	public ContratoCredito criar(CriarContratoCreditoRequest request, UsuarioPrincipal usuario) {
		Agente banco = buscarBancoAutenticado(usuario);
		PedidoAluguel pedido = pedidoRepository.findById(request.pedidoId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido não encontrado."));
		if (pedido.status() != StatusPedido.APROVADO
				|| pedido.contratoCreditoId() != null
				|| contratoRepository.findByPedidoId(pedido.id()).isPresent()) {
			throw new ResponseStatusException(
					HttpStatus.CONFLICT,
					"O contrato exige um pedido aprovado e ainda sem contrato de crédito.");
		}
		ContratoCredito salvo = contratoRepository.save(new ContratoCredito(
				null,
				pedido.id(),
				banco.id(),
				request.valorFinanciado(),
				request.prazoMeses(),
				SituacaoCredito.ATIVO));
		pedidoRepository.save(comContrato(pedido, salvo.id(), StatusPedido.CONTRATO_EM_EXECUCAO));
		return salvo;
	}

	public ContratoCredito atualizar(String id, AtualizarContratoCreditoRequest request, UsuarioPrincipal usuario) {
		ContratoCredito atual = buscarPorId(id, usuario);
		verificarEdicao(atual, usuario);
		return contratoRepository.save(new ContratoCredito(
				atual.id(),
				atual.pedidoId(),
				atual.agenteBancoId(),
				request.valorFinanciado(),
				request.prazoMeses(),
				request.situacao()));
	}

	@Transactional
	public void excluir(String id, UsuarioPrincipal usuario) {
		ContratoCredito contrato = buscarPorId(id, usuario);
		verificarEdicao(contrato, usuario);
		PedidoAluguel pedido = pedidoRepository.findById(contrato.pedidoId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "O pedido associado não foi encontrado."));
		pedidoRepository.save(comContrato(pedido, null, StatusPedido.APROVADO));
		contratoRepository.deleteById(id);
	}

	private Agente buscarBancoAutenticado(UsuarioPrincipal usuario) {
		if (usuario.perfil() != PerfilUsuario.AGENTE || usuario.perfilId() == null) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Somente um agente bancário pode criar contratos.");
		}
		Agente banco = agenteRepository.findById(usuario.perfilId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "O agente bancário não foi encontrado."));
		if (banco.tipo() != TipoAgente.BANCO) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Somente um banco pode conceder crédito.");
		}
		return banco;
	}

	private boolean agenteBanco(String agenteId) {
		return agenteRepository.findById(agenteId)
				.map(agente -> agente.tipo() == TipoAgente.BANCO)
				.orElse(false);
	}

	private void verificarAcesso(ContratoCredito contrato, UsuarioPrincipal usuario) {
		if (usuario.perfil() == PerfilUsuario.ADMIN) return;
		if (usuario.perfil() == PerfilUsuario.AGENTE
				&& contrato.agenteBancoId().equals(usuario.perfilId())
				&& agenteBanco(usuario.perfilId())) return;
		if (usuario.perfil() == PerfilUsuario.CLIENTE
				&& pedidoRepository.findById(contrato.pedidoId())
						.map(pedido -> pedido.clienteId().equals(usuario.perfilId()))
						.orElse(false)) return;
		throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Você não pode acessar este contrato.");
	}

	private void verificarEdicao(ContratoCredito contrato, UsuarioPrincipal usuario) {
		if (usuario.perfil() == PerfilUsuario.ADMIN) return;
		if (usuario.perfil() != PerfilUsuario.AGENTE
				|| !contrato.agenteBancoId().equals(usuario.perfilId())
				|| !agenteBanco(usuario.perfilId())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Somente o banco responsável pode alterar o contrato.");
		}
	}

	private PedidoAluguel comContrato(PedidoAluguel pedido, String contratoId, StatusPedido status) {
		return new PedidoAluguel(
				pedido.id(),
				pedido.clienteId(),
				pedido.automovelId(),
				pedido.dataInicio(),
				pedido.dataFim(),
				pedido.dataCriacao(),
				status,
				pedido.agenteResponsavelId(),
				pedido.avaliacao(),
				contratoId);
	}
}
