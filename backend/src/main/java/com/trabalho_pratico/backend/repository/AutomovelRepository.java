package com.trabalho_pratico.backend.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.trabalho_pratico.backend.model.Automovel;
import com.trabalho_pratico.backend.model.TipoProprietario;

public interface AutomovelRepository extends MongoRepository<Automovel, String> {
	Optional<Automovel> findByPlaca(String placa);

	Optional<Automovel> findByIdentificador(String identificador);

	boolean existsByProprietarioTipoAndProprietarioId(TipoProprietario tipo, String proprietarioId);
}
