package com.tup.programacion3.dto.pedido;

import com.tup.programacion3.dto.producto.ProductoResponseDTO;
import com.tup.programacion3.model.entities.DetallePedido;

import java.math.BigDecimal;

public record DetallePedidoResponseDTO(
        String nombre,
        BigDecimal precioUnitario,
        int cantidad,
        BigDecimal subTotal,
        ProductoResponseDTO producto
) {
    public static DetallePedidoResponseDTO toDto(DetallePedido detalle) {
        return new DetallePedidoResponseDTO(
                detalle.getProductoNombre(),
                detalle.getPrecioUnitario(),
                detalle.getCantidad(),
                detalle.getSubTotal(),
                detalle.getProducto() != null ? ProductoResponseDTO.toDto(detalle.getProducto()) : null
        );
    }
}
