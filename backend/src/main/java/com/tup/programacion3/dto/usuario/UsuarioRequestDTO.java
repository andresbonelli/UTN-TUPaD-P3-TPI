package com.tup.programacion3.dto.usuario;

import com.tup.programacion3.controller.validation.OnCreate;
import com.tup.programacion3.controller.validation.OnUpdate;
import com.tup.programacion3.model.entities.Usuario;
import com.tup.programacion3.model.enums.Rol;
import jakarta.validation.constraints.*;

public record UsuarioRequestDTO(
        @NotBlank(message = "El nombre del usuario debe ser informado", groups = {OnCreate.class})
        @Size(min = 2, max = 50, message = "El nombre debe tener entre 2 y 50 caracteres", groups = {OnCreate.class, OnUpdate.class})
        String nombre,
        
        @NotBlank(message = "El apellido del usuario debe ser informado", groups = {OnCreate.class})
        @Size(min = 2, max = 50, message = "El apellido debe tener entre 2 y 50 caracteres", groups = {OnCreate.class, OnUpdate.class})
        String apellido,

        @NotBlank(message = "El mail del usuario debe ser informado", groups = {OnCreate.class})
        @Null(message = "El mail del usuario no puede ser modificado", groups = {OnUpdate.class})
        @Email(message = "Formato de email inválido", groups = {OnCreate.class})
        String mail,

        @Size(min = 10, max = 10, message = "El número celular debe tener 10 caracteres", groups = {OnCreate.class, OnUpdate.class})
        @Pattern(regexp = "\\d+", message = "Formato de celular inválido", groups = {OnCreate.class, OnUpdate.class})
        String celular,
        
        @NotBlank(message = "La clave del usuario debe ser informada", groups = {OnCreate.class})
        @Null(message = "La clave del usuario no puede ser modificada", groups = {OnUpdate.class})
        @Size(min = 6, message = "La clave debe tener al menos 6 caracteres", groups = {OnCreate.class})
        String clave,
        
        @NotNull(message = "El rol del usuario debe ser especificado", groups = {OnCreate.class})
        Rol rol
) {
    public Usuario toEntity() {
        return Usuario.builder()
                .nombre(this.nombre)
                .apellido(this.apellido)
                .mail(this.mail.toLowerCase())
                .celular(this.celular)
                .hashClave(this.clave)
                .rol(this.rol)
                .build();
    }

    /**
     * Este metodo protege los campos que no deben cambiar nunca por regla de negocio
     * como el email y el ROL y actualiza el resto en metodos PUT/PATCH.
     * @param usuario el usuario a modificar
     */
    public void applyTo(Usuario usuario) {
        if (this.nombre != null) {
            usuario.setNombre(this.nombre);
        }
        if (this.apellido != null) {
            usuario.setApellido(this.apellido);
        }
        if (this.celular != null) {
            usuario.setCelular(this.celular);
        }
    }
}
