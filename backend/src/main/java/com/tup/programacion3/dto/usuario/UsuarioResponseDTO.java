package com.tup.programacion3.dto.usuario;

import com.tup.programacion3.model.entities.Usuario;
import com.tup.programacion3.model.enums.Rol;

public record UsuarioResponseDTO(
        Long id,
        String nombre,
        String apellido,
        String mail,
        String celular,
        Rol rol
) {
    public static UsuarioResponseDTO toDto(Usuario usuario) {
        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getMail(),
                usuario.getCelular(),
                usuario.getRol()
        );
    }

    public String nombreCompleto() {
        return this.nombre + " " + this.apellido;
    }
}
