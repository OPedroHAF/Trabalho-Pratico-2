package com.trabalho_pratico.backend.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.trabalho_pratico.backend.model.Agente;
import com.trabalho_pratico.backend.model.TipoAgente;

public interface AgenteRepository extends MongoRepository<Agente, String> {
	boolean existsByCnpj(String cnpj);

	boolean existsByCnpjAndIdNot(String cnpj, String id);

	java.util.List<Agente> findByTipo(TipoAgente tipo);
}
