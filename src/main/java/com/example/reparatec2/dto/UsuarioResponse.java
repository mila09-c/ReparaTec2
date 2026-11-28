package com.example.reparatec2.dto;

import com.example.reparatec2.models.Usuario;
import java.util.List;

public record UsuarioResponse(
        int id,
        String name,
        String email,
        String role,
        List<String> roles
) {
    public static UsuarioResponse from(Usuario u) {
        return new UsuarioResponse(
                u.getId(),
                u.getNombre(),
                u.getCorreo(),
                u.getRol(),
                List.of(u.getRol())
        );
    }
}
