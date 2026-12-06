package com.trabalho_pratico.backend.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.trabalho_pratico.backend.dto.RegistroAgenteRequest;
import com.trabalho_pratico.backend.dto.RegistroClienteRequest;
import com.trabalho_pratico.backend.dto.UsuarioResponse;
import com.trabalho_pratico.backend.model.Agente;
import com.trabalho_pratico.backend.model.Cliente;
import com.trabalho_pratico.backend.model.PerfilUsuario;
import com.trabalho_pratico.backend.model.Usuario;
import com.trabalho_pratico.backend.repository.AgenteRepository;
import com.trabalho_pratico.backend.repository.ClienteRepository;
import com.trabalho_pratico.backend.repository.UsuarioRepository;

@Service
public class AuthService {
	private final UsuarioRepository usuarioRepository;
	private final ClienteRepository clienteRepository;
	private final AgenteRepository agenteRepository;
	private final PasswordEncoder passwordEncoder;
	private final String chaveProvisionamentoAgente;

	public AuthService(
			UsuarioRepository usuarioRepository,
			ClienteRepository clienteRepository,
			AgenteRepository agenteRepository,
			PasswordEncoder passwordEncoder,
			@Value("${app.agent-registration-key:}") String chaveProvisionamentoAgente) {
		this.usuarioRepository = usuarioRepository;
		this.clienteRepository = clienteRepository;
		this.agenteRepository = agenteRepository;
		this.passwordEncoder = passwordEncoder;
		this.chaveProvisionamentoAgente = chaveProvisionamentoAgente;
	}

	@Transactional
	public UsuarioResponse registrarCliente(RegistroClienteRequest request) {
		String email = normalizarEmail(request.email());
		garantirEmailDisponivel(email);

		Cliente cliente = request.cliente();
		Cliente salvo = clienteRepository.save(new Cliente(
				null,
				cliente.nome(),
				cliente.cpf(),
				cliente.rg(),
				cliente.profissao(),
				cliente.endereco(),
				cliente.rendimentos()));
		Usuario usuario = usuarioRepository.save(new Usuario(
				null,
				email,
				passwordEncoder.encode(request.senha()),
				PerfilUsuario.CLIENTE,
				salvo.id()));

		return resposta(usuario);
	}

	@Transactional
	public UsuarioResponse registrarAgente(RegistroAgenteRequest request) {
		if (chaveProvisionamentoAgente.isBlank()
				|| !MessageDigest.isEqual(
						chaveProvisionamentoAgente.getBytes(StandardCharsets.UTF_8),
						request.chaveProvisionamento().getBytes(StandardCharsets.UTF_8))) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Chave de provisionamento inválida.");
		}

		String email = normalizarEmail(request.email());
		garantirEmailDisponivel(email);

		Agente agente = request.agente();
		Agente salvo = agenteRepository.save(new Agente(
				null,
				agente.nome(),
				agente.cnpj(),
				agente.endereco(),
				agente.tipo()));
		Usuario usuario = usuarioRepository.save(new Usuario(
				null,
				email,
				passwordEncoder.encode(request.senha()),
				PerfilUsuario.AGENTE,
				salvo.id()));

		return resposta(usuario);
	}

	private void garantirEmailDisponivel(String email) {
		if (usuarioRepository.existsByEmail(email)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Este e-mail já está cadastrado.");
		}
	}

	private String normalizarEmail(String email) {
		return email.trim().toLowerCase(Locale.ROOT);
	}

	private UsuarioResponse resposta(Usuario usuario) {
		return new UsuarioResponse(usuario.id(), usuario.email(), usuario.perfil(), usuario.perfilId());
	}
}
