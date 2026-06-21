package com.tup.programacion3.dto.categoria;

import com.tup.programacion3.controller.validation.OnCreate;
import com.tup.programacion3.controller.validation.OnUpdate;
import com.tup.programacion3.model.entities.Categoria;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaRequestDTO(
        // Atributos obligatorios se exigen SOLO al crear (POST)
        @NotBlank(message = "El nombre de la categoria es obligatorio", groups = {OnCreate.class})
        @Size(min = 2, max = 50, message = "El nombre de la categoria debe tener entre 2 y 50 caracteres", groups = {OnCreate.class, OnUpdate.class})
        String nombre,

        @NotBlank(message = "La descripcion de la categoria es obligatoria", groups = {OnCreate.class})
        @Size(min = 2, max = 1000, message = "La descripcion de la categoria debe tener entre 2 y 1000 caracteres", groups = {OnCreate.class, OnUpdate.class})
        String descripcion
) {
    public Categoria toEntity() {
        return Categoria.builder()
                .nombre(this.nombre)
                .descripcion(this.descripcion)
                .build();
    }
    public void applyTo(Categoria categoria) {
        if (null != this.nombre) {
            categoria.setNombre(this.nombre);
        }
        if (null != this.descripcion) {
            categoria.setDescripcion(this.descripcion);
        }
    }
}
