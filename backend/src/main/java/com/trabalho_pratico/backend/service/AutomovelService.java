package com.trabalho_pratico.backend.service;

import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.trabalho_pratico.backend.model.Agente;
import com.trabalho_pratico.backend.model.Automovel;
import com.trabalho_pratico.backend.model.PerfilUsuario;
import com.trabalho_pratico.backend.model.TipoAgente;
import com.trabalho_pratico.backend.model.TipoProprietario;
import com.trabalho_pratico.backend.repository.AgenteRepository;
import com.trabalho_pratico.backend.repository.AutomovelRepository;
import com.trabalho_pratico.backend.repository.ClienteRepository;
import com.trabalho_pratico.backend.repository.PedidoAluguelRepository;
import com.trabalho_pratico.backend.security.UsuarioPrincipal;

@Service
public class AutomovelService {
	private final AutomovelRepository automovelRepository;
	private final ClienteRepository clienteRepository;
	private final AgenteRepository agenteRepository;
	private final PedidoAluguelRepository pedidoRepository;

	public AutomovelService(
			AutomovelRepository automovelRepository,
			ClienteRepository clienteRepository,
			AgenteRepository agenteRepository,
			PedidoAluguelRepository pedidoRepository) {
		this.automovelRepository = automovelRepository;
		this.clienteRepository = clienteRepository;
		this.agenteRepository = agenteRepository;
		this.pedidoRepository = pedidoRepository;
	}

	public List<Automovel> listar() {
		return automovelRepository.findAll();
	}

	public Automovel buscarPorId(String id) {
		return automovelRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Automóvel não encontrado."));
	}

	public Automovel criar(Automovel dados, UsuarioPrincipal usuario) {
		verificarAgenteOuAdministrador(usuario);
		verificarProprietario(dados.proprietarioTipo(), dados.proprietarioId());
		verificarIdentificadoresDisponiveis(dados, null);
		return automovelRepository.save(copiar(dados, null));
	}

	public Automovel atualizar(String id, Automovel dados, UsuarioPrincipal usuario) {
		verificarAgenteOuAdministrador(usuario);
		buscarPorId(id);
		verificarProprietario(dados.proprietarioTipo(), dados.proprietarioId());
		verificarIdentificadoresDisponiveis(dados, id);
		return automovelRepository.save(copiar(dados, id));
	}

	public void excluir(String id, UsuarioPrincipal usuario) {
		verificarAgenteOuAdministrador(usuario);
		buscarPorId(id);
		if (pedidoRepository.existsByAutomovelId(id)) {
			throw new ResponseStatusException(
					HttpStatus.CONFLICT,
					"Não é possível excluir um automóvel associado a pedidos de aluguel.");
		}
		automovelRepository.deleteById(id);
	}

	private void verificarProprietario(TipoProprietario tipo, String proprietarioId) {
		if (tipo == TipoProprietario.CLIENTE) {
			if (!clienteRepository.existsById(proprietarioId)) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O cliente proprietário não foi encontrado.");
			}
			return;
		}

		Agente agente = agenteRepository.findById(proprietarioId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "O proprietário não foi encontrado."));
		TipoAgente tipoAgente = tipo == TipoProprietario.BANCO ? TipoAgente.BANCO : TipoAgente.EMPRESA;
		if (agente.tipo() != tipoAgente) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O tipo do proprietário não corresponde ao automóvel.");
		}
	}

	private void verificarIdentificadoresDisponiveis(Automovel dados, String id) {
		String placa = dados.placa().trim().toUpperCase(Locale.ROOT);
		String identificador = dados.identificador().trim();
		boolean placaEmUso = automovelRepository.findByPlaca(placa)
				.filter(automovel -> !automovel.id().equals(id))
				.isPresent();
		boolean identificadorEmUso = automovelRepository.findByIdentificador(identificador)
				.filter(automovel -> !automovel.id().equals(id))
				.isPresent();
		if (placaEmUso) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta placa já está cadastrada.");
		}
		if (identificadorEmUso) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Este identificador já está cadastrado.");
		}
	}

	private Automovel copiar(Automovel dados, String id) {
		return new Automovel(
				id,
				dados.marca().trim(),
				dados.modelo().trim(),
				dados.ano(),
				dados.placa().trim().toUpperCase(Locale.ROOT),
				dados.identificador().trim(),
				dados.proprietarioTipo(),
				dados.proprietarioId());
	}

	private void verificarAgenteOuAdministrador(UsuarioPrincipal usuario) {
		if (usuario.perfil() == PerfilUsuario.CLIENTE) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Operação permitida apenas a agentes.");
		}
	}
}
