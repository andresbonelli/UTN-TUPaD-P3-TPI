package com.tup.programacion3.dto.usuario;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UsuarioRegistroRequestDTO (
        @Size(min = 2, max = 50, message = "El nombre debe tener entre 2 y 50 caracteres")
        String nombre,

        @Size(min = 2, max = 50, message = "El apellido debe tener entre 2 y 50 caracteres")
        String apellido,

        @NotBlank(message = "El mail es obligatorio")
        @Email(message = "Formato de email inválido")
        String mail,

        @Size(min = 10, max = 10, message = "El número celular debe tener 10 caracteres")
        @Pattern(regexp = "\\d+", message = "Formato de celular inválido")
        String celular,

        @Size(min = 6, message = "La clave debe tener al menos 6 caracteres")
        @NotBlank(message = "La clave es obligatoria")
        String clave,

        @Size(min = 6, message = "La clave debe tener al menos 6 caracteres")
        @NotBlank(message = "Debes confirmar tu clave")
        String confirmarClave
){
}
