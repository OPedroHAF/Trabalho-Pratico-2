package com.trabalho_pratico.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.trabalho_pratico.backend.model.ContratoCredito;

public interface ContratoCreditoRepository extends MongoRepository<ContratoCredito, String> {
	List<ContratoCredito> findByAgenteBancoId(String agenteBancoId);

	Optional<ContratoCredito> findByPedidoId(String pedidoId);

	boolean existsByAgenteBancoId(String agenteBancoId);
}
