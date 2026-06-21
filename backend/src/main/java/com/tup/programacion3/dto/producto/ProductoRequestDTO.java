package com.tup.programacion3.dto.producto;

import com.tup.programacion3.controller.validation.OnCreate;
import com.tup.programacion3.controller.validation.OnUpdate;
import com.tup.programacion3.model.entities.Categoria;
import com.tup.programacion3.model.entities.Producto;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductoRequestDTO(
        @NotBlank(message = "El nombre del producto no puede estar vacío", groups = {OnCreate.class})
        @Size(min = 2, max = 50, message = "El nombre del producto debe tener entre 2 y 50 caracteres", groups = {OnCreate.class, OnUpdate.class})
        String nombre,

        @NotNull(message = "El precio del producto debe ser especificado", groups = {OnCreate.class})
        @Min(value = 0, message = "El precio del producto debe ser mayor o igual a 0", groups = {OnCreate.class, OnUpdate.class})
        BigDecimal precio,

        String descripcion,

        @NotNull(message = "El stock del producto debe ser especificado", groups = {OnCreate.class})
        @Min(value = 0, message = "El stock del producto debe ser mayor o igual a 0", groups = {OnCreate.class, OnUpdate.class})
        Integer stock,

        String imagen,

        @NotNull(message = "La disponibilidad del producto debe ser especificada", groups = {OnCreate.class})
        Boolean disponible,

        @NotNull(message = "La categoría del producto debe ser especificada", groups = {OnCreate.class})
        Long categoriaId
) {
    public Producto toEntity(Categoria categoria) {
        return Producto.builder()
                .nombre(this.nombre)
                .precio(this.precio)
                .descripcion(this.descripcion)
                .stock(this.stock)
                .imagen(this.imagen)
                .disponible(this.disponible)
                .categoria(categoria)
                .build();
    }
    public void applyTo(Producto producto, Categoria categoria) {
        if (null != this.nombre) {
            producto.setNombre(this.nombre);
        }
        if (null != this.precio) {
            producto.setPrecio(this.precio);
        }
        if (null != this.descripcion) {
            producto.setDescripcion(this.descripcion);
        }
        if (null != this.stock) {
            producto.setStock(this.stock);
        }
        if (null != this.imagen) {
            producto.setImagen(this.imagen);
        }
        if (null != this.disponible) {
            producto.setDisponible(this.disponible);
        }
        if (null != categoria) {
            producto.setCategoria(categoria);
        }
    }
}
