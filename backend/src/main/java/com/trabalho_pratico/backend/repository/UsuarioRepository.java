package com.trabalho_pratico.backend.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.trabalho_pratico.backend.model.PerfilUsuario;
import com.trabalho_pratico.backend.model.Usuario;

public interface UsuarioRepository extends MongoRepository<Usuario, String> {
	Optional<Usuario> findByEmail(String email);

	boolean existsByEmail(String email);

	void deleteByPerfilIdAndPerfil(String perfilId, PerfilUsuario perfil);
}
