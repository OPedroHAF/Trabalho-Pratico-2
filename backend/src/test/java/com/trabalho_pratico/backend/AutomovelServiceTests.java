package com.trabalho_pratico.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.trabalho_pratico.backend.model.Automovel;
import com.trabalho_pratico.backend.model.PerfilUsuario;
import com.trabalho_pratico.backend.model.TipoProprietario;
import com.trabalho_pratico.backend.repository.AgenteRepository;
import com.trabalho_pratico.backend.repository.AutomovelRepository;
import com.trabalho_pratico.backend.repository.ClienteRepository;
import com.trabalho_pratico.backend.repository.PedidoAluguelRepository;
import com.trabalho_pratico.backend.security.UsuarioPrincipal;
import com.trabalho_pratico.backend.service.AutomovelService;

class AutomovelServiceTests {
	private final AutomovelRepository automovelRepository = mock(AutomovelRepository.class);
	private final ClienteRepository clienteRepository = mock(ClienteRepository.class);
	private final AgenteRepository agenteRepository = mock(AgenteRepository.class);
	private final PedidoAluguelRepository pedidoRepository = mock(PedidoAluguelRepository.class);
	private final AutomovelService service = new AutomovelService(
			automovelRepository,
			clienteRepository,
			agenteRepository,
			pedidoRepository);

	@Test
	void clienteNaoPodeCadastrarAutomovel() {
		Automovel automovel = new Automovel(
				null,
				"Marca",
				"Modelo",
				2024,
				"ABC1D23",
				"identificador-1",
				TipoProprietario.CLIENTE,
				"cliente-1");

		ResponseStatusException erro = assertThrows(
				ResponseStatusException.class,
				() -> service.criar(
						automovel,
						new UsuarioPrincipal("usuario-1", "cliente@example.com", "hash", PerfilUsuario.CLIENTE, "cliente-1")));

		assertEquals(HttpStatus.FORBIDDEN, erro.getStatusCode());
		verify(automovelRepository, never()).save(automovel);
	}
}
