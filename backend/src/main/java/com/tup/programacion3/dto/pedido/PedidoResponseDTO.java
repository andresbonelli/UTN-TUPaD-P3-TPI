package com.tup.programacion3.dto.pedido;

import com.tup.programacion3.dto.usuario.UsuarioResponseDTO;
import com.tup.programacion3.model.entities.Pedido;
import com.tup.programacion3.model.enums.Estado;
import com.tup.programacion3.model.enums.FormaPago;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public record PedidoResponseDTO(
        Long id,
        LocalDate fecha,
        Estado estado,
        BigDecimal total,
        FormaPago formaPago,
        List<DetallePedidoResponseDTO> detalles,
        UsuarioResponseDTO usuario,
        String telefono,
        String direccion
) {
    public static PedidoResponseDTO toDto(Pedido pedido, boolean conUsuario) {
        return new PedidoResponseDTO(
                pedido.getId(),
                pedido.getFecha(),
                pedido.getEstado(),
                pedido.getTotal(),
                pedido.getFormaPago(),
                pedido.getDetallePedidos().stream()
                        .map(DetallePedidoResponseDTO::toDto)
                        .collect(Collectors.toList()),
                conUsuario
                        ? pedido.getUsuario() != null ? UsuarioResponseDTO.toDto(pedido.getUsuario()) : null
                        : null,
                pedido.getTelefono(),
                pedido.getDireccion()
        );
    }
}
