package com.trabalho_pratico.backend.dto;

import com.trabalho_pratico.backend.model.PerfilUsuario;

public record UsuarioResponse(String id, String email, PerfilUsuario perfil, String perfilId) {
}
