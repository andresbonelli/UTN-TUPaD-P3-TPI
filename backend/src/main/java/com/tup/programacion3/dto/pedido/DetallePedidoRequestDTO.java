package com.tup.programacion3.dto.pedido;

import com.tup.programacion3.controller.validation.OnCreate;
import com.tup.programacion3.controller.validation.OnUpdate;
import com.tup.programacion3.model.entities.DetallePedido;
import com.tup.programacion3.model.entities.Producto;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * DTO interno para modificar el detalle de un pedido existente.
 * La modificacion de un detalle es manejada por la entidad padre Pedido.
 */
public record DetallePedidoRequestDTO(
        @NotNull(message = "La cantidad del detalle es obligatoria", groups = {OnCreate.class})
        @Min(value = 1, message = "La cantidad debe ser mayor o igual a 1", groups = {OnCreate.class, OnUpdate.class})
        int cantidad,

        @NotNull(message = "El ID de producto del detalle es obligatorio", groups = {OnCreate.class})
        Long productoId
) {
    public DetallePedido toEntity(Producto producto) {
        return DetallePedido.builder()
                .cantidad(this.cantidad)
                .productoNombre(producto.getNombre())
                .precioUnitario(producto.getPrecio())
                .producto(producto)
                .build();
    }
}
