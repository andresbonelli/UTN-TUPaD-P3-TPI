package com.tup.programacion3.dto.categoria;

import com.tup.programacion3.model.entities.Categoria;

public record CategoriaResponseDTO(
        Long id,
        String nombre,
        String descripcion
){
    public static CategoriaResponseDTO toDto(Categoria categoria) {
        return new CategoriaResponseDTO(
                categoria.getId(),
                categoria.getNombre(),
                categoria.getDescripcion()
        );
    }
}
