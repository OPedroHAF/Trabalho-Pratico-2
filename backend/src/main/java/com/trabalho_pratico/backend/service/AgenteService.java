package com.trabalho_pratico.backend.service;

import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.trabalho_pratico.backend.dto.CriarAgenteRequest;
import com.trabalho_pratico.backend.model.Agente;
import com.trabalho_pratico.backend.model.PerfilUsuario;
import com.trabalho_pratico.backend.model.TipoAgente;
import com.trabalho_pratico.backend.model.TipoProprietario;
import com.trabalho_pratico.backend.model.Usuario;
import com.trabalho_pratico.backend.repository.AgenteRepository;
import com.trabalho_pratico.backend.repository.AutomovelRepository;
import com.trabalho_pratico.backend.repository.ContratoCreditoRepository;
import com.trabalho_pratico.backend.repository.PedidoAluguelRepository;
import com.trabalho_pratico.backend.repository.UsuarioRepository;
import com.trabalho_pratico.backend.security.UsuarioPrincipal;

@Service
public class AgenteService {
	private final AgenteRepository agenteRepository;
	private final UsuarioRepository usuarioRepository;
	private final AutomovelRepository automovelRepository;
	private final PedidoAluguelRepository pedidoRepository;
	private final ContratoCreditoRepository contratoRepository;
	private final PasswordEncoder passwordEncoder;

	public AgenteService(
			AgenteRepository agenteRepository,
			UsuarioRepository usuarioRepository,
			AutomovelRepository automovelRepository,
			PedidoAluguelRepository pedidoRepository,
			ContratoCreditoRepository contratoRepository,
			PasswordEncoder passwordEncoder) {
		this.agenteRepository = agenteRepository;
		this.usuarioRepository = usuarioRepository;
		this.automovelRepository = automovelRepository;
		this.pedidoRepository = pedidoRepository;
		this.contratoRepository = contratoRepository;
		this.passwordEncoder = passwordEncoder;
	}

	public List<Agente> listar(UsuarioPrincipal usuario) {
		if (usuario.perfil() == PerfilUsuario.CLIENTE) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso permitido apenas a agentes.");
		}
		return agenteRepository.findAll();
	}

	public Agente buscarPorId(String id, UsuarioPrincipal usuario) {
		if (usuario.perfil() == PerfilUsuario.CLIENTE) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso permitido apenas a agentes.");
		}
		return agenteRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agente não encontrado."));
	}

	@Transactional
	public Agente criar(CriarAgenteRequest request, UsuarioPrincipal usuario) {
		verificarAdministrador(usuario);
		String email = request.email().trim().toLowerCase(Locale.ROOT);
		if (usuarioRepository.existsByEmail(email)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Este e-mail já está cadastrado.");
		}
		if (agenteRepository.existsByCnpj(request.agente().cnpj())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Este CNPJ já está cadastrado.");
		}

		Agente dados = request.agente();
		Agente salvo = agenteRepository.save(new Agente(
				null,
				dados.nome(),
				dados.cnpj(),
				dados.endereco(),
				dados.tipo()));
		usuarioRepository.save(new Usuario(
				null,
				email,
				passwordEncoder.encode(request.senha()),
				PerfilUsuario.AGENTE,
				salvo.id()));
		return salvo;
	}

	public Agente atualizar(String id, Agente dados, UsuarioPrincipal usuario) {
		verificarAdministrador(usuario);
		Agente atual = buscarPorIdAdministrador(id);
		if (agenteRepository.existsByCnpjAndIdNot(dados.cnpj(), id)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Este CNPJ já está cadastrado.");
		}
		if (atual.tipo() != dados.tipo() && possuiVinculos(atual)) {
			throw new ResponseStatusException(
					HttpStatus.CONFLICT,
					"Não é possível alterar o tipo de um agente com automóveis, análises ou contratos associados.");
		}
		return agenteRepository.save(new Agente(
				id,
				dados.nome(),
				dados.cnpj(),
				dados.endereco(),
				dados.tipo()));
	}

	@Transactional
	public void excluir(String id, UsuarioPrincipal usuario) {
		verificarAdministrador(usuario);
		Agente agente = buscarPorIdAdministrador(id);
		if (possuiVinculos(agente)) {
			throw new ResponseStatusException(
					HttpStatus.CONFLICT,
					"Não é possível excluir um agente associado a automóveis, análises ou contratos.");
		}
		agenteRepository.deleteById(id);
		usuarioRepository.deleteByPerfilIdAndPerfil(id, PerfilUsuario.AGENTE);
	}

	private Agente buscarPorIdAdministrador(String id) {
		return agenteRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agente não encontrado."));
	}

	private boolean possuiVinculos(Agente agente) {
		TipoProprietario tipoProprietario = agente.tipo() == TipoAgente.BANCO
				? TipoProprietario.BANCO
				: TipoProprietario.EMPRESA;
		return automovelRepository.existsByProprietarioTipoAndProprietarioId(tipoProprietario, agente.id())
				|| pedidoRepository.existsByAgenteResponsavelId(agente.id())
				|| contratoRepository.existsByAgenteBancoId(agente.id());
	}

	private void verificarAdministrador(UsuarioPrincipal usuario) {
		if (usuario.perfil() != PerfilUsuario.ADMIN) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Operação permitida apenas a administradores.");
		}
	}
}
