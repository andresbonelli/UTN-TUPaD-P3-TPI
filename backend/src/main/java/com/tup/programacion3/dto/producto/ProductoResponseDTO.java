package com.tup.programacion3.dto.producto;

import com.tup.programacion3.dto.categoria.CategoriaResponseDTO;
import com.tup.programacion3.model.entities.Producto;

import java.math.BigDecimal;

public record ProductoResponseDTO(
        Long id,
        String nombre,
        BigDecimal precio,
        String descripcion,
        int stock,
        String imagen,
        Boolean disponible,
        CategoriaResponseDTO categoria
) {
    public static ProductoResponseDTO toDto(Producto producto) {
        return new ProductoResponseDTO(
                producto.getId(),
                producto.getNombre(),
                producto.getPrecio(),
                producto.getDescripcion(),
                producto.getStock(),
                producto.getImagen(),
                producto.isDisponible(),
                null != producto.getCategoria() ? CategoriaResponseDTO.toDto(producto.getCategoria()) : null
        );
    }
}
