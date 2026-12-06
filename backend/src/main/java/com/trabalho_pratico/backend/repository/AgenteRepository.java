package com.trabalho_pratico.backend.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.trabalho_pratico.backend.model.Agente;

public interface AgenteRepository extends MongoRepository<Agente, String> {
}
