package com.trabalho_pratico.backend.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "usuarios")
public record Usuario(
		@Id String id,
		@Indexed(unique = true) String email,
		String senhaHash,
		PerfilUsuario perfil,
		String perfilId) {
	@Override
	public String toString() {
		return "Usuario[id=" + id + ", email=" + email + ", perfil=" + perfil + ", perfilId=" + perfilId + "]";
	}
}
