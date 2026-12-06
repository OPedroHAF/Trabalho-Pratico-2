package com.trabalho_pratico.backend.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.trabalho_pratico.backend.model.Cliente;

public interface ClienteRepository extends MongoRepository<Cliente, String> {
}
