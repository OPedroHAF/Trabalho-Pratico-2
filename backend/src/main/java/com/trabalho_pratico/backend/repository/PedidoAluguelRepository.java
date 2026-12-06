package com.trabalho_pratico.backend.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.trabalho_pratico.backend.model.PedidoAluguel;
import com.trabalho_pratico.backend.model.StatusPedido;

public interface PedidoAluguelRepository extends MongoRepository<PedidoAluguel, String> {
	List<PedidoAluguel> findByClienteIdOrderByDataCriacaoDesc(String clienteId);

	List<PedidoAluguel> findByStatusOrderByDataCriacaoAsc(StatusPedido status);

	List<PedidoAluguel> findByAutomovelIdAndStatusIn(String automovelId, List<StatusPedido> statuses);

	boolean existsByAutomovelId(String automovelId);

	boolean existsByAgenteResponsavelId(String agenteResponsavelId);

	boolean existsByClienteId(String clienteId);
}
